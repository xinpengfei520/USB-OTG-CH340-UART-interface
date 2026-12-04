package com.xpf.ch340_host

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/**
 * Per-app language selection.
 *
 * An empty locale list means "follow the system language", which is the
 * default for a fresh install. AppCompat persists the override on Android 12
 * and lower through the [androidx.appcompat.app.AppLocalesMetadataHolderService]
 * declared in the manifest.
 */
object AppLocale {

    /** Language tags used by the picker. `""` means follow the system. */
    val tags = arrayOf("", "en", "zh-CN", "ja", "ko")

    fun selectionIndex(): Int {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (locales.isEmpty) return 0
        val language = locales[0]?.language ?: return 0
        return tags.indexOfFirst { tag ->
            tag.isNotEmpty() &&
                LocaleListCompat.forLanguageTags(tag)[0]?.language == language
        }.coerceAtLeast(0)
    }

    fun setLanguage(tag: String) {
        val locales = if (tag.isEmpty()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(tag)
        }
        // Recreates the current Activity so the new resources are applied.
        AppCompatDelegate.setApplicationLocales(locales)
    }
}
