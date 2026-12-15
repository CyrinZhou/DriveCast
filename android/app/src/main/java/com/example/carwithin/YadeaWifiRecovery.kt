package com.example.carwithin

/** One request per selected AP appearance; a cancelled/failed request needs rediscovery or user retry. */
internal class YadeaWifiRecovery {
    data class Identity(val ssid: String, val bssid: String) {
        fun matches(ssid: String, bssid: String) = this.ssid == ssid && this.bssid.equals(bssid, true)
    }
    data class Attempt(val generation: Long, val target: Identity)

    private var generation = 0L
    private var target: Identity? = null
    private var enabled = false
    private var pending: Attempt? = null
    private var active: Attempt? = null
    private var blocked = false
    private var absentAfterFailure = false
    private var nextAt = 0L

    fun configure(target: Identity?, enabled: Boolean) {
        if (this.target == target && this.enabled == enabled) return
        generation++
        this.target = target
        this.enabled = enabled
        pending = null
        active = null
        blocked = false
        absentAfterFailure = false
        nextAt = 0
    }

    /** Saving association metadata must not invalidate the callback that owns that network. */
    fun remember(target: Identity) {
        if (active?.target == target || pending?.target == target) return
        configure(target, enabled)
    }

    fun select(target: Identity, enabled: Boolean) {
        generation++
        this.target = target
        this.enabled = enabled
        pending = null
        active = null
        blocked = false
        absentAfterFailure = false
        nextAt = 0
    }

    fun observed(visible: Boolean) {
        if (!blocked) return
        if (!visible) absentAfterFailure = true
        else if (absentAfterFailure) {
            blocked = false
            absentAfterFailure = false
        }
    }

    fun begin(now: Long): Attempt? {
        if (!enabled || target == null || pending != null || blocked || now < nextAt) return null
        return Attempt(++generation, checkNotNull(target)).also { pending = it; active = it }
    }

    fun isCurrent(attempt: Attempt) = enabled && (pending == attempt || active == attempt) && target == attempt.target

    fun succeeded(attempt: Attempt): Boolean {
        if (!isCurrent(attempt)) return false
        pending = null
        active = attempt
        blocked = false
        absentAfterFailure = false
        return true
    }

    fun failed(attempt: Attempt): Boolean {
        if (!isCurrent(attempt)) return false
        pending = null
        active = null
        blocked = true
        absentAfterFailure = false
        return true
    }

    fun lost(attempt: Attempt, now: Long): Boolean {
        if (!enabled || active != attempt || target != attempt.target) return false
        pending = null
        active = null
        blocked = false
        nextAt = now + 3_000
        return true
    }

    fun retry() {
        if (pending != null) return
        pending = null
        active = null
        blocked = false
        absentAfterFailure = false
        nextAt = 0
    }
}
