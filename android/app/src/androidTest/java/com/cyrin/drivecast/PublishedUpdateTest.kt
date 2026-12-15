package com.cyrin.drivecast

import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.security.MessageDigest

// Opt-in release acceptance: run only after the matching stable Release is public.
class PublishedUpdateTest {
    @Test fun publicReleaseCanBeDiscoveredAndDownloadedWithTheInstalledSignature() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("verifyPublishedRelease") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val update = checkNotNull(AndroidUpdates.inspect())
        assertEquals(BuildConfig.VERSION_NAME, update.version)
        assertEquals(BuildConfig.VERSION_CODE, update.build)
        assertTrue(update.download.startsWith("${AppIdentity.REPOSITORY}/releases/download/"))
        val downloaded = AndroidUpdateInstaller.download(context, update, forInstall = false) { }
        try {
            assertTrue(downloaded.isFile)
            assertEquals(update.size, downloaded.length())
            val hash = MessageDigest.getInstance("SHA-256").digest(downloaded.readBytes())
                .joinToString("") { "%02x".format(it) }
            assertEquals(update.sha256, hash)
            assertTrue(AndroidUpdates.history().any { it.tag == update.release.tag })
        } finally {
            downloaded.delete()
        }
    }
}
