package com.example.carwithin

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.*
import android.net.wifi.*
import android.os.Build
import android.os.Handler
import java.net.Inet4Address
import java.util.Locale

/** Owns Wi-Fi discovery and a request for the selected instrument AP across its full lifetime. */
internal class YadeaWifi(
    private val context: Context,
    private val main: Handler,
    private val onRoute: (P2pController.Route?) -> Unit,
    private val onStatus: (String) -> Unit,
    private val onCandidates: (List<AccessPoint>, Boolean) -> Unit = { _, _ -> },
) {
    data class AccessPoint(val ssid: String, val bssid: String, val secured: Boolean, val level: Int,
                          val scanTimestampMicros: Long = 0L) {
        fun identity() = YadeaWifiRecovery.Identity(ssid, bssid.uppercase(Locale.ROOT))
    }

    private val wifi = context.applicationContext.getSystemService(WifiManager::class.java)
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    private val saved = context.getSharedPreferences("yadea_wifi", Context.MODE_PRIVATE)
    private val recovery = YadeaWifiRecovery()
    private var enabled = false
    private var closed = false
    private var request: ConnectivityManager.NetworkCallback? = null
    private var requestedNetwork: Network? = null
    private var selectedAttempt: YadeaWifiRecovery.Attempt? = null
    private var selected: AccessPoint? = null
    private var selectedPassword = ""
    private var suggested: WifiNetworkSuggestion? = null
    private var linked: P2pController.Route? = null
    private var linkedPoint: AccessPoint? = null
    private var nextRequestAt = 0L
    private var lastScanAttempt = Long.MIN_VALUE
    private var lastScanStartedAtMicros = Long.MIN_VALUE
    private var lastScanAccepted = false
    private var manualScanRequested = false
    private var provisionalTarget: YadeaWifiRecovery.Identity? = null
    private var suggestedTarget: YadeaWifiRecovery.Identity? = null
    private var choosingTarget = false
    private val retry = object : Runnable {
        override fun run() {
            if (!enabled || closed) return
            if (linked == null) scanAndConnect(manual = false)
            refresh()
            main.postDelayed(this, 15_000)
        }
    }
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (!enabled) return
            if (intent?.action == WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
                scanAndConnect(manual = false, freshScanResults = true)
            refresh()
        }
    }
    private val observer = object : ConnectivityManager.NetworkCallback() {
        override fun onLinkPropertiesChanged(network: Network, properties: LinkProperties) { main.post { refresh() } }
        override fun onLost(network: Network) { main.post { refresh() } }
    }

    init {
        val filter = IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION).apply {
            addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION)
        }
        if (Build.VERSION.SDK_INT >= 33) context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        else context.registerReceiver(receiver, filter)
        connectivity.registerNetworkCallback(NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build(), observer)
    }

    fun enable(value: Boolean) {
        if (closed || enabled == value) return
        enabled = value
        recovery.configure(remembered()?.identity(), value)
        main.removeCallbacks(retry)
        if (value) main.post(retry) else {
            releaseRequest()
            linked = null
            linkedPoint = null
            removeAutoJoinSuggestion()
        }
    }

    fun scan() {
        choosingTarget = remembered() == null
        manualScanRequested = true
        onStatus("正在扫描仪表热点…")
        scanAndConnect(manual = true)
    }

    fun reconnect() {
        enable(true)
        refresh()
        if (linked != null) return
        if (request != null) return
        if (remembered() == null) { scan(); return }
        choosingTarget = false
        manualScanRequested = true
        recovery.retry()
        scanAndConnect(manual = true)
    }

    fun choose(point: AccessPoint) {
        if (closed || !enabled || !DeviceCatalog.matchesYadeaNetwork(point.ssid, point.bssid, null, null)) return
        choosingTarget = false
        manualScanRequested = false
        onCandidates(emptyList(), false)
        val password = YadeaWifiCredentials.password(point.ssid, point.bssid, point.secured,
            remembered()?.identity(), saved.getString("password", null)) ?: return
        startConnection(point, password, automatic = false)
    }

    fun cancelChoice() {
        choosingTarget = false
        manualScanRequested = false
        onCandidates(emptyList(), false)
    }

    @Suppress("DEPRECATION")
    private fun scanAndConnect(manual: Boolean, freshScanResults: Boolean = false) {
        if (!enabled || closed) return
        if (manual && request == null) recovery.retry()
        if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            onStatus("请允许精确位置和附近 Wi-Fi 权限以扫描仪表")
            return
        }
        val now = android.os.SystemClock.elapsedRealtime()
        val shouldStartScan = lastScanAttempt == Long.MIN_VALUE || now - lastScanAttempt >= 15_000
        if (shouldStartScan) {
            lastScanAttempt = now
            val startedAtMicros = android.os.SystemClock.elapsedRealtimeNanos() / 1_000L
            lastScanAccepted = runCatching { wifi.startScan() }
                .onFailure { onStatus("Wi-Fi 扫描请求失败，请检查手机 Wi-Fi 和定位开关") }.getOrDefault(false)
            lastScanStartedAtMicros = if (lastScanAccepted) startedAtMicros else Long.MIN_VALUE
        }
        val freshScan = freshScanResults && lastScanAccepted || manual && shouldStartScan && lastScanAccepted
        val freshResults = visiblePoints().filter { it.isFreshScanResult(now) }
        // startScan() is frequently throttled or returns false on Android. A recent scan result is
        // still useful for presenting / connecting the current instrument, so do not make a new
        // scan request's return value the only way to recognize a nearby AP.
        val remembered = remembered()
        if (choosingTarget) {
            val points = visiblePoints().filter {
                DeviceCatalog.matchesYadeaNetwork(it.ssid, it.bssid, null, null) &&
                    (it.scanTimestampMicros > 0 || currentPoint()?.identity() == it.identity())
            }
            onCandidates(points, true)
            if (points.isNotEmpty()) onStatus("请选择自己的仪表热点")
            else onStatus("正在扫描仪表热点…")
            return
        }
        if (remembered == null && provisionalTarget == null) return
        if (manualScanRequested && shouldStartScan && lastScanAccepted && !freshScanResults) {
            if (manual) onStatus("已发起扫描，等待仪表热点扫描结果…")
            return
        }
        if (remembered == null || provisionalTarget != null) {
            val points = when {
                freshScan -> freshResults
                manualScanRequested && (!shouldStartScan || !lastScanAccepted) -> visiblePoints().filter { it.scanTimestampMicros > 0 }
                else -> emptyList()
            }
            val provisional = provisionalTarget
            if (provisional != null) {
                val matches = points.filter { DeviceCatalog.matchesYadeaNetwork(it.ssid, it.bssid, null, null) }
                val identity = YadeaWifiTarget.preferredOrStrongest(
                    matches.map { YadeaWifiTarget.Candidate(it.identity(), it.level) }, provisional,
                )
                val point = identity?.let { target -> matches.firstOrNull { it.identity() == target } }
                recovery.configure(point?.identity() ?: provisional, true)
                if (freshScan || manual) recovery.observed(point != null)
                if (point != null && request == null && now >= nextRequestAt) {
                    manualScanRequested = false
                    if (point.identity() != provisional) recovery.select(point.identity(), true)
                    val password = YadeaWifiCredentials.password(point.ssid, point.bssid, point.secured, null, null)
                    if (password != null) startConnection(point, password, automatic = true)
                    else onStatus("已发现雅迪仪表热点 ${point.ssid}，但无法生成默认密码")
                } else if (point == null && manual) {
                    manualScanRequested = false
                    onStatus("扫描完成，暂未发现仪表热点；将继续自动扫描")
                }
                return
            }
            val matches = points.filter {
                DeviceCatalog.matchesYadeaNetwork(it.ssid, it.bssid, null, null)
            }
            if (matches.isNotEmpty()) {
                // Select once on first discovery, then pin this full identity after association.
                val target = YadeaWifiTarget.preferredOrStrongest(
                    matches.map { YadeaWifiTarget.Candidate(it.identity(), it.level) }, provisional,
                )
                    ?: return
                val point = matches.first { it.identity() == target }
                provisionalTarget = point.identity()
                recovery.select(point.identity(), true)
                manualScanRequested = false
                val password = YadeaWifiCredentials.password(point.ssid, point.bssid, point.secured, null, null)
                if (password != null) startConnection(point, password, automatic = true)
                else onStatus("已发现雅迪仪表热点 ${point.ssid}，但无法生成默认密码")
            } else if (manual || manualScanRequested) {
                manualScanRequested = false
                onStatus("扫描完成，暂未发现仪表热点；将继续自动扫描")
            }
            return
        }
        val points = when {
            freshScan -> freshResults
            manualScanRequested && (!shouldStartScan || !lastScanAccepted) -> visiblePoints().filter { it.scanTimestampMicros > 0 }
            else -> emptyList()
        }
        val candidates = points.filter { DeviceCatalog.matchesYadeaNetwork(it.ssid, it.bssid, null, null) }
        val visible = candidates.firstOrNull { it.identity() == remembered.identity() }
        recovery.configure(remembered.identity(), true)
        if (freshScan || manual) recovery.observed(visible != null)
        if (request != null || linked != null || now < nextRequestAt) return
        if (visible == null) {
            val fallback = YadeaWifiTarget.preferredOrStrongest(
                candidates.map { YadeaWifiTarget.Candidate(it.identity(), it.level) }, remembered.identity(),
            )?.let { identity -> candidates.firstOrNull { it.identity() == identity } }
            if (fallback != null) {
                // Some Yadea clusters expose a different SSID or BSSID after a restart. Keep
                // reconnect pinned to that newly discovered AP after this one-time fallback.
                provisionalTarget = fallback.identity()
                recovery.select(fallback.identity(), true)
                manualScanRequested = false
                val password = YadeaWifiCredentials.password(fallback.ssid, fallback.bssid,
                    fallback.secured, null, null)
                if (password != null) startConnection(fallback, password, automatic = true)
                else onStatus("已发现雅迪仪表热点 ${fallback.ssid}，但无法生成默认密码")
            } else if (manual) {
                onStatus(if (lastScanAccepted) "已发起扫描，等待仪表热点出现" else "扫描受系统限制，暂未发现上次连接的仪表")
            }
            return
        }
        val point = visible
        val password = YadeaWifiCredentials.password(point.ssid, point.bssid, point.secured,
            remembered.identity(), saved.getString("password", null))
        if (password == null) {
            onStatus("仪表热点默认密码不可用，检查车型和热点名称")
            return
        }
        startConnection(point, password, automatic = true)
    }

    @Suppress("DEPRECATION")
    private fun scanResults(): List<AccessPoint> {
        if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return emptyList()
        val results = try { wifi.scanResults } catch (_: SecurityException) { return emptyList() }
        return results.filter { DeviceCatalog.yadeaCandidate(it.SSID) }
            .map { AccessPoint(it.SSID, it.BSSID, it.capabilities.contains("WPA") || it.capabilities.contains("WEP"), it.level, it.timestamp) }
            .distinctBy { it.bssid.lowercase(Locale.ROOT) }
            .sortedByDescending { it.level }
    }

    @Suppress("DEPRECATION")
    private fun visiblePoints(): List<AccessPoint> = (scanResults() + listOfNotNull(currentPoint()))
        .distinctBy { it.identity() }

    private fun AccessPoint.isFreshScanResult(nowMillis: Long): Boolean = scanTimestampMicros > 0 &&
        (lastScanStartedAtMicros == Long.MIN_VALUE || scanTimestampMicros >= lastScanStartedAtMicros) &&
        (nowMillis - scanTimestampMicros / 1_000L) in 0..45_000

    private fun remembered(): AccessPoint? {
        val ssid = saved.getString("ssid", null) ?: return null
        val bssid = saved.getString("bssid", null) ?: return null
        return AccessPoint(ssid, bssid, saved.getBoolean("secured", true), 0)
    }

    private fun startConnection(point: AccessPoint, password: String, automatic: Boolean) {
        if (!automatic) {
            recovery.select(point.identity(), true)
            provisionalTarget = point.identity()
        }
        connectRequest(point, password, automatic)
    }

    private fun connectRequest(point: AccessPoint, password: String, automatic: Boolean) {
        if (closed || !enabled || !DeviceCatalog.yadeaCandidate(point.ssid)) return
        if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
            Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.NEARBY_WIFI_DEVICES) != PackageManager.PERMISSION_GRANTED) {
            onStatus("请允许精确位置和附近 Wi-Fi 权限后连接仪表")
            return
        }
        if (point.secured && !YadeaWifiCredentials.valid(password)) {
            onStatus("无法生成有效的仪表热点密码，请检查车型和热点名称")
            return
        }
        val identity = point.identity()
        val attempt = recovery.begin(android.os.SystemClock.elapsedRealtime()) ?: return
        releaseRequest()
        selectedAttempt = attempt
        selected = point
        selectedPassword = password
        nextRequestAt = android.os.SystemClock.elapsedRealtime() + 3_000
        onStatus(if (automatic) "正在连接仪表热点，首次连接请确认系统弹窗"
            else "正在连接仪表热点，首次连接请确认系统弹窗")
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                val specifier = WifiNetworkSpecifier.Builder()
                    .setSsid(point.ssid).setBssid(MacAddress.fromString(point.bssid))
                if (point.secured) specifier.setWpa2Passphrase(password)
                val callback = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        main.post {
                            if (request !== this || !enabled || !recovery.isCurrent(attempt)) return@post
                            recovery.succeeded(attempt)
                            requestedNetwork = network
                            onStatus("手机已连接仪表热点，正在识别仪表地址…")
                            refresh()
                        }
                    }
                    override fun onLinkPropertiesChanged(network: Network, properties: LinkProperties) {
                        main.post {
                            if (request !== this || !enabled || !recovery.isCurrent(attempt)) return@post
                            recovery.succeeded(attempt)
                            requestedNetwork = network
                            refresh()
                        }
                    }
                    override fun onLost(network: Network) {
                        main.post {
                            if (request !== this || !recovery.isCurrent(attempt)) return@post
                            recovery.lost(attempt, android.os.SystemClock.elapsedRealtime())
                            releaseRequest()
                            refresh()
                        }
                    }
                    override fun onUnavailable() {
                        main.post {
                            if (request !== this || !recovery.isCurrent(attempt)) return@post
                            recovery.failed(attempt)
                            releaseRequest()
                            onStatus("仪表热点连接未成功，等待热点重新出现后自动重试")
                            refresh()
                        }
                    }
                }
                request = callback
                connectivity.requestNetwork(NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                    .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .setNetworkSpecifier(specifier.build()).build(), callback)
            } else {
                val configuration = WifiConfiguration().apply {
                    SSID = "\"${point.ssid}\""
                    BSSID = point.bssid
                    if (point.secured) preSharedKey = "\"$password\""
                    else allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE)
                }
                val id = wifi.configuredNetworks?.firstOrNull {
                    it.SSID == configuration.SSID && it.BSSID.equals(point.bssid, true)
                }?.networkId ?: wifi.addNetwork(configuration)
                check(id >= 0 && wifi.enableNetwork(id, true)) { "系统拒绝连接仪表 Wi-Fi" }
                wifi.reconnect()
            }
        } catch (_: SecurityException) {
            recovery.failed(attempt)
            releaseRequest()
            onStatus("系统未允许 Wi-Fi 连接，请检查附近设备和位置权限")
        } catch (error: Exception) {
            recovery.failed(attempt)
            releaseRequest()
            onStatus("仪表热点连接失败：${error.message}")
        }
    }

    /** Save the candidate once the selected secured AP has accepted the Wi-Fi association. */
    fun confirm() {
        val point = linkedPoint ?: return
        if (!DeviceCatalog.matchesYadeaNetwork(point.ssid, point.bssid, selected?.ssid, selected?.bssid) &&
            !DeviceCatalog.matchesYadeaNetwork(point.ssid, point.bssid, remembered()?.ssid, remembered()?.bssid)) return
        val previousTarget = remembered()?.identity()
        val password = if (selected?.identity() == point.identity()) selectedPassword
            else if (remembered()?.identity() == point.identity()) saved.getString("password", "").orEmpty()
            else YadeaWifiCredentials.defaultPassword(point.ssid, point.bssid).orEmpty()
        saved.edit().putString("ssid", point.ssid).putString("bssid", point.bssid)
            .putBoolean("secured", point.secured).putString("password", password).apply()
        provisionalTarget = null
        recovery.remember(point.identity())
        if (Build.VERSION.SDK_INT >= 30 && (!point.secured || YadeaWifiCredentials.valid(password))) runCatching {
            if (previousTarget != point.identity()) removeAutoJoinSuggestion()
            val suggestion = WifiNetworkSuggestion.Builder().setSsid(point.ssid)
                .setBssid(MacAddress.fromString(point.bssid))
                .setIsAppInteractionRequired(false).setIsInitialAutojoinEnabled(true)
            if (point.secured) suggestion.setWpa2Passphrase(password)
            suggested?.let { wifi.removeNetworkSuggestions(listOf(it)) }
            suggested = suggestion.build()
            suggestedTarget = point.identity()
            wifi.addNetworkSuggestions(listOf(checkNotNull(suggested)))
        }
    }

    @Suppress("DEPRECATION")
    private fun currentPoint(): AccessPoint? = runCatching {
        val info = wifi.connectionInfo
        val ssid = info.ssid?.removeSurrounding("\"") ?: return@runCatching null
        val bssid = info.bssid ?: return@runCatching null
        if (!DeviceCatalog.yadeaCandidate(ssid)) return@runCatching null
        AccessPoint(ssid, bssid, true, info.rssi)
    }.getOrNull()

    fun refresh() {
        if (!enabled || closed) return
        val current = currentPoint()
        val known = remembered()
        val networks = (listOfNotNull(requestedNetwork) + connectivity.allNetworks).distinct().filter {
            connectivity.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }
        val next = networks.firstNotNullOfOrNull { network ->
            val capabilities = connectivity.getNetworkCapabilities(network) ?: return@firstNotNullOfOrNull null
            if (!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return@firstNotNullOfOrNull null
            val info = if (Build.VERSION.SDK_INT >= 29) capabilities.transportInfo as? WifiInfo else null
            val ssid = info?.ssid?.removeSurrounding("\"")
            val bssid = info?.bssid?.takeUnless { it == "02:00:00:00:00:00" } ?: current?.bssid
            val networkName = ssid?.takeUnless { it == "<unknown ssid>" }
                ?: current?.ssid?.takeIf { networks.size == 1 }
            val explicitRequest = selected != null && (network == requestedNetwork ||
                Build.VERSION.SDK_INT < 29 && current?.identity() == selected?.identity())
            val matches = explicitRequest || DeviceCatalog.matchesYadeaNetwork(networkName, bssid, known?.ssid, known?.bssid)
            if (!matches) return@firstNotNullOfOrNull null
            val properties = connectivity.getLinkProperties(network) ?: return@firstNotNullOfOrNull null
            val localAddresses = properties.linkAddresses.mapNotNull {
                val address = it.address as? Inet4Address ?: return@mapNotNull null
                if (address.isLinkLocalAddress || address.isLoopbackAddress) return@mapNotNull null
                YadeaWifiRoute.LocalAddress(address, it.prefixLength)
            }
            val gateways = properties.routes.mapNotNull {
                (it.gateway as? Inet4Address)?.takeIf { _ -> it.isDefaultRoute }
            }
            val address = YadeaWifiRoute.resolve(
                localAddresses, gateways,
                isYadeaNetwork = explicitRequest || DeviceCatalog.yadeaCandidate(networkName),
            ) ?: return@firstNotNullOfOrNull null
            val remote = address.remote
            val local = address.local
            val connectedPoint = if (explicitRequest) selected else current?.takeIf {
                it.identity().matches(networkName.orEmpty(), bssid.orEmpty())
            } ?: known?.takeIf { it.identity().matches(networkName.orEmpty(), bssid.orEmpty()) }
            if (connectedPoint != null && (explicitRequest || known?.identity() == connectedPoint.identity())) {
                selected = connectedPoint
                val password = if (selectedPassword.isNotEmpty()) selectedPassword
                    else saved.getString("password", "").orEmpty()
                selectedPassword = password
                if (explicitRequest || known?.identity() != connectedPoint.identity()) {
                    saved.edit().putString("ssid", connectedPoint.ssid).putString("bssid", connectedPoint.bssid)
                        .putBoolean("secured", connectedPoint.secured).putString("password", password).apply()
                    provisionalTarget = null
                    // Preserve the active attempt so onLost can release and reconnect this AP.
                    recovery.remember(connectedPoint.identity())
                    registerAutoJoinSuggestion(connectedPoint, password)
                }
            }
            if (explicitRequest) selectedAttempt?.let(recovery::succeeded)
            linkedPoint = connectedPoint
            P2pController.Route(null, properties.interfaceName.orEmpty(), local, remote, network)
        }
        if (next == null) linkedPoint = null
        if (next != linked) {
            linked = next
            if (next != null && choosingTarget) {
                choosingTarget = false
                onCandidates(emptyList(), false)
            }
            onRoute(next)
        } else if (next == null && requestedNetwork != null && selected != null) {
            onStatus("手机已连接仪表热点，正在识别仪表地址…")
        }
    }

    private fun registerAutoJoinSuggestion(point: AccessPoint, password: String) {
        if (Build.VERSION.SDK_INT < 30 || point.secured && !YadeaWifiCredentials.valid(password)) return
        runCatching {
            if (suggestedTarget != null && suggestedTarget != point.identity()) removeAutoJoinSuggestion()
            val suggestion = WifiNetworkSuggestion.Builder().setSsid(point.ssid)
                .setBssid(MacAddress.fromString(point.bssid))
                .setIsAppInteractionRequired(false).setIsInitialAutojoinEnabled(true)
            if (point.secured) suggestion.setWpa2Passphrase(password)
            suggested?.let { wifi.removeNetworkSuggestions(listOf(it)) }
            suggested = suggestion.build()
            wifi.addNetworkSuggestions(listOf(checkNotNull(suggested)))
        }
    }

    private fun removeAutoJoinSuggestion() {
        if (Build.VERSION.SDK_INT >= 29) suggested?.let { runCatching { wifi.removeNetworkSuggestions(listOf(it)) } }
        suggested = null
        suggestedTarget = null
    }

    private fun releaseRequest() {
        request?.let { runCatching { connectivity.unregisterNetworkCallback(it) } }
        request = null
        requestedNetwork = null
        selectedAttempt = null
    }

    fun close() {
        if (closed) return
        enable(false)
        closed = true
        context.unregisterReceiver(receiver)
        connectivity.unregisterNetworkCallback(observer)
    }
}
