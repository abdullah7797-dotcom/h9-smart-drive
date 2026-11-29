package com.h9smartdrive.app.ui

/**
 * Keeps every displayed numeric run on the vehicle screen in Latin digits.
 * This also normalizes Arabic/Persian decimal and grouping separators that can
 * arrive from an Arabic system locale or an OEM service string.
 */
internal fun String.toEnglishNumerals(): String = buildString(length) {
    this@toEnglishNumerals.forEach { character ->
        append(
            when (character) {
                in '٠'..'٩' -> '0' + (character - '٠')
                in '۰'..'۹' -> '0' + (character - '۰')
                '٫' -> '.'
                '٬' -> ','
                else -> character
            },
        )
    }
}
