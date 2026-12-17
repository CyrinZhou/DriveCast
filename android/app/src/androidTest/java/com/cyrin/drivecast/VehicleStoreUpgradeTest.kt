package com.cyrin.drivecast

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.test.platform.app.InstrumentationRegistry
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Exercises persisted pairing with Android's actual non-exportable keys. */
class VehicleStoreUpgradeTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val prefs get() = context.getSharedPreferences("ninebot_vehicle", Context.MODE_PRIVATE)
    private val keys get() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private fun createKey(alias: String): SecretKey {
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
        return generator.generateKey()
    }

    private fun reset() {
        prefs.edit().clear().commit()
        val store = keys
        listOf("previous-product.ninebot.vehicle.v1", "unused-product.ninebot.vehicle.v1",
            "drivecast.ninebot.vehicle.v1").filter(store::containsAlias).forEach(store::deleteEntry)
    }

    private fun requireEmptyPairingStore() {
        // Never clear an existing user's pairing data when the suite runs on a phone.
        assumeTrue("Pairing upgrade tests require an empty test installation",
            prefs.all.isEmpty() && keys.aliases().asSequence().none { it.endsWith(".ninebot.vehicle.v1") })
    }

    @Test fun existingPairingSurvivesRenamedApplicationIdentityAndNewVehicleSave() {
        requireEmptyPairingStore()
        try {
            val previousAlias = "previous-product.ninebot.vehicle.v1"
            val key = createKey(previousAlias)
            val first = NinebotVehicle("00:11:22:33:44:55", "Vehicle A", 0)
            val firstPassword = ByteArray(32) { it.toByte() }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            cipher.updateAAD(first.address.toByteArray(Charsets.UTF_8))
            val entry = JSONObject().put("name", first.name).put("serial", first.serialLength)
                .put("key", Base64.encodeToString(cipher.iv + cipher.doFinal(firstPassword), Base64.NO_WRAP))
            assertTrue(prefs.edit().putString("garage", JSONObject().put(first.address, entry).toString())
                .putString("selected_address", first.address).commit())

            val store = VehicleStore(context)
            assertEquals(first, store.snapshot(NinebotBleState()).saved)
            assertArrayEquals(firstPassword, store.load(first))
            val second = NinebotVehicle("00:11:22:33:44:66", "Vehicle B", 0)
            val secondPassword = ByteArray(32) { (it + 1).toByte() }
            store.save(second, secondPassword)
            val reopened = VehicleStore(context)
            assertArrayEquals(firstPassword, reopened.load(first))
            assertArrayEquals(secondPassword, reopened.load(second))
            assertFalse(keys.containsAlias("drivecast.ninebot.vehicle.v1"))
        } finally { reset() }
    }

    @Test fun freshInstallationCreatesCurrentIdentityWithoutUsingUnrelatedOldKey() {
        requireEmptyPairingStore()
        try {
            createKey("unused-product.ninebot.vehicle.v1")
            val vehicle = NinebotVehicle("00:11:22:33:44:77", "Vehicle C", 0)
            val password = ByteArray(32) { (it + 2).toByte() }
            VehicleStore(context).save(vehicle, password)
            assertTrue(keys.containsAlias("drivecast.ninebot.vehicle.v1"))
            assertArrayEquals(password, VehicleStore(context).load(vehicle))
        } finally { reset() }
    }
}
