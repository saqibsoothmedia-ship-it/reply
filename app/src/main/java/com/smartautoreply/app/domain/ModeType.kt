package com.smartautoreply.app.domain

import androidx.annotation.StringRes
import com.smartautoreply.app.R

/**
 * The six reply modes.
 * [priority]: lower wins when several modes are active at once (only possible when
 * "Allow multiple modes" is on). [displayOrder]: order on the dashboard.
 */
enum class ModeType(
    val emoji: String,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val priority: Int,
    val displayOrder: Int,
    /** Card accent colour on the dashboard (ARGB). */
    val color: Long,
) {
    NAMAZ("🕌", R.string.mode_namaz, R.string.mode_namaz_desc, 0, 0, 0xFF1FA463),
    BUSY("💼", R.string.mode_busy, R.string.mode_busy_desc, 4, 1, 0xFF1E88E5),
    SLEEP("😴", R.string.mode_sleep, R.string.mode_sleep_desc, 2, 2, 0xFF5E35B1),
    DRIVING("🚗", R.string.mode_driving, R.string.mode_driving_desc, 1, 3, 0xFFF4511E),
    DND("🔕", R.string.mode_dnd, R.string.mode_dnd_desc, 3, 4, 0xFFE53935),
    CUSTOM("✈️", R.string.mode_custom, R.string.mode_custom_desc, 5, 5, 0xFF8E24AA);

    companion object {
        fun fromName(name: String?): ModeType? = entries.firstOrNull { it.name == name }
    }
}

enum class ActivationSource { NONE, MANUAL, SCHEDULE, PRAYER }
