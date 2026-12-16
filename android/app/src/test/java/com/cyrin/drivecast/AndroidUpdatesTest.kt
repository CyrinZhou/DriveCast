package com.cyrin.drivecast

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class AndroidUpdatesTest {
    private val tag = "android-v1.0.1"
    private val apk = "DriveCast-Android-1.0.1.apk"
    private val base = "${AndroidUpdates.REPO}/releases/download/$tag/"

    private fun manifest() = JSONObject()
        .put("schemaVersion", 1).put("product", "DriveCast").put("platform", "android")
        .put("applicationId", "com.cyrin.drivecast").put("versionName", "1.0.1")
        .put("versionCode", 2).put("buildNumber", 1).put("minSdk", 26)
        .put("releaseTag", tag).put("apkName", apk).put("size", 128)
        .put("sha256", "a".repeat(64)).put("certificateSha256", "b".repeat(64))
        .put("notes", "新仓库发布与更新")

    private fun release(withManifest: Boolean = true) = JSONObject().apply {
        put("tag_name", tag).put("name", "DriveCast 1.0.1").put("draft", false).put("prerelease", false)
        put("assets", JSONArray().apply {
            if (withManifest) put(JSONObject().put("name", "update.json").put("size", 512)
                .put("browser_download_url", base + "update.json"))
            put(JSONObject().put("name", apk).put("size", 128)
                .put("browser_download_url", base + apk).put("digest", "sha256:" + "a".repeat(64)))
        })
    }

    private fun inspect(json: JSONObject = manifest(), entry: JSONObject = release()): AndroidUpdates.Update? =
        AndroidUpdates.inspectWith { url, _ ->
            when {
                url.startsWith("https://api.github.com/repos/CyrinZhou/DriveCast/releases?") -> JSONArray().put(entry).toString()
                url == base + "update.json" -> json.toString()
                else -> error("Unexpected update URL: $url")
            }
        }

    @Test fun releaseResolvesOnlyToDriveCastAndTheCanonicalAsset() {
        assertTrue(AndroidUpdates.supportsCurrentApplication)
        val update = checkNotNull(inspect())
        assertEquals(2, update.build)
        assertEquals(base + apk, update.download)
        assertEquals("1.0.1", update.version)
        assertEquals(128L, update.size)
    }

    @Test fun rejectsForeignApplicationOrProduct() {
        for ((key, value) in listOf("applicationId" to "com.xmz28.carwithin", "product" to "CarWithin",
            "platform" to "ios", "apkName" to "Other.apk", "certificateSha256" to "invalid")) {
            assertThrows(IllegalStateException::class.java) { inspect(manifest().put(key, value)) }
        }
    }

    @Test fun rejectsAnAssetWhoseHashOrDownloadUrlWasChanged() {
        for ((key, value) in listOf("digest" to "sha256:" + "f".repeat(64),
            "browser_download_url" to "https://example.com/$apk")) {
            val entry = release()
            entry.getJSONArray("assets").getJSONObject(1).put(key, value)
            assertThrows(IllegalStateException::class.java) { inspect(entry = entry) }
        }
    }

    @Test fun missingLatestManifestFailsInsteadOfSilentlyHidingAnIncompleteRelease() {
        assertThrows(IllegalStateException::class.java) { inspect(entry = release(withManifest = false)) }
    }

    @Test fun draftAndPrereleaseDoNotOfferAnUpdate() {
        assertNull(inspect(entry = release().put("draft", true)))
        assertNull(inspect(entry = release().put("prerelease", true)))
        assertNull(AndroidUpdates.inspectWith { _, _ -> "[]" })
    }

    @Test fun apiRateLimitFallsBackToThePublicLatestManifest() {
        val calls = mutableListOf<String>()
        val update = AndroidUpdates.inspectWith { url, _ ->
            calls += url
            if (url.startsWith("https://api.github.com/")) throw IOException("HTTP 403")
            assertEquals("${AndroidUpdates.REPO}/releases/latest/download/update.json", url)
            manifest().toString()
        }
        assertEquals(2, update?.build)
        assertEquals(base + apk, update?.download)
        assertEquals(2, calls.size)
    }

    @Test fun aFailedLatestAssetDoesNotFallBackToAnOlderRelease() {
        var calls = 0
        assertThrows(IOException::class.java) {
            AndroidUpdates.inspectWith { url, _ ->
                calls++
                if (url.contains("api.github.com")) JSONArray().put(release()).toString()
                else throw IOException("Missing latest update.json")
            }
        }
        assertEquals(2, calls)
    }

    @Test fun directManifestRejectsForeignProductsAndUnsafeTags() {
        for ((key, value) in listOf("product" to "CarWithin", "releaseTag" to "../other")) {
            assertThrows(IllegalStateException::class.java) {
                AndroidUpdates.inspectLatestWith { _, _ -> manifest().put(key, value).toString() }
            }
        }
    }
}
