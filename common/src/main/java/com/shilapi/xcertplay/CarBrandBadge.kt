// SPDX-License-Identifier: AGPL-3.0-only
package com.shilapi.xcertplay

import com.shilapi.xcertplay.host.R

/**
 * Single source of truth for the packaged car badge. The settings preview and the icon actually
 * sent to the iPhone both read this enum, so the default can never drift from the preview.
 */
enum class CarBrandBadge(
    val key: String,
    val iconRawRes: Int,
) {
    DEFAULT("default", R.raw.ic_car_brand),
    ;

    companion object {
        /** Stored values from older builds or unknown keys fall back to the default badge. */
        fun fromKey(key: String?): CarBrandBadge =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}
