// SPDX-License-Identifier: AGPL-3.0-only
package com.shilapi.xcertplay

import android.os.Environment
import com.shilapi.xcertplay.host.R
import java.io.File
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28, 33], qualifiers = "en", manifest = Config.NONE)
class CarBrandBadgePickerTest {

    @Test fun thePackagedBadgeIsSentToTheIphoneAndUnknownKeysFallBackToIt() {
        val activity = Robolectric.buildActivity(CarPlayHostActivity::class.java).get()
        activity.setTheme(android.R.style.Theme_Material_NoActionBar)
        fun defaultIconBytes(): ByteArray =
            CarPlayHostActivity::class.java.getDeclaredMethod("defaultAirPlayIconBytes")
                .apply { isAccessible = true }.invoke(activity) as ByteArray
        val packaged = activity.resources.openRawResource(CarBrandBadge.DEFAULT.iconRawRes).use { it.readBytes() }
        assertArrayEquals(packaged, defaultIconBytes())
        // Old BYD preset keys or unknown stored keys fall back to the packaged badge.
        AirPlayPersistence.saveCarBrand(activity, "denza")
        assertArrayEquals(packaged, defaultIconBytes())
        AirPlayPersistence.saveCarBrand(activity, "mystery")
        assertArrayEquals(packaged, defaultIconBytes())
    }

    @Test fun localImagePickerFindsImagesInDiplaysOwnPicturesFolder() {
        val activity = Robolectric.buildActivity(DiPlayActivity::class.java).get()
        val folder = activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!
        folder.mkdirs()
        val logo = File(folder, "my-brand.png").apply { writeBytes(byteArrayOf(1, 2, 3)) }
        try {
            val images = activity.queryLocalImages()
            assertTrue(images.any { it.name == logo.name && it.uri.scheme == "file" })
        } finally {
            logo.delete()
        }
    }

    @Test fun theDefaultBrandNameIsNotByd() {
        assertEquals("XPENG", AirPlayPersistence.DEFAULT_OEM_LABEL)
    }
}
