// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.handwriting.plugin

/** Keyboard languages that ML Kit only knows with a script. */
private val TAG_ALIASES = mapOf(
    "zh" to "zh-Hani-CN", "zh-cn" to "zh-Hani-CN", "zh-hans" to "zh-Hani-CN",
    "zh-tw" to "zh-Hani-TW", "zh-hant" to "zh-Hani-TW",
    "zh-hk" to "zh-Hani-HK", "zh-hant-hk" to "zh-Hani-HK", "zh-mo" to "zh-Hani-HK", "zh-hant-mo" to "zh-Hani-HK",
    "sr" to "sr-Cyrl", "sr-latn" to "sr-Latn-RS",
    "mn" to "mn-Cyrl", "ky" to "ky-Cyrl", "tg" to "tg-Cyrl",
    "az" to "az-Latn-AZ", "uz" to "uz-Latn", "tk" to "tk-Latn",
    "fil" to "fil-Latn", "tl" to "fil-Latn", "ceb" to "ceb-Latn", "haw" to "haw-Latn",
    "jv" to "jv-Latn", "su" to "su-Latn", "mi" to "mi-Latn", "gd" to "gd-Latn", "bo" to "bo-Tibt"
)

/** The tag in [allSupported] that reads the writing of [language], or null if there is none. */
internal fun matchLanguageTag(language: String, allSupported: Set<String>): String? {
    if (allSupported.contains(language)) {
        return language
    }

    val parts = ArrayList<String>()
    var start = 0
    while (true) {
        val idx = language.indexOf('-', start)
        if (idx == -1) {
            parts.add(language.substring(start))
            break
        }
        parts.add(language.substring(start, idx))
        start = idx + 1
    }
    if (parts.isEmpty()) return null

    val lang = parts[0]
    val part1 = if (parts.size > 1) parts[1] else null
    val part2 = if (parts.size > 2) parts[2] else null
    val script = part1?.takeIf { it.length == 4 }
    val region = part1?.takeIf { it.length in 2..3 } ?: part2?.takeIf { it.length in 2..3 }

    val candidates = ArrayList<String>()
    if (script != null) {
        if (region != null) {
            candidates.add("$lang-$script-$region")
        }
        candidates.add("$lang-$script")
    } else if (region != null) {
        candidates.add("$lang-$region")
    }
    candidates.add(lang)

    for (candidate in candidates) {
        for (supported in allSupported) {
            if (supported.equals(candidate, ignoreCase = true)) {
                return supported
            }
        }
        val alias = TAG_ALIASES[candidate.lowercase()] ?: continue
        // "uz-Cyrl" must not end up with the Latin model of "uz"
        if (candidate == lang && script != null && !alias.contains("-$script", ignoreCase = true)) return null
        return allSupported.firstOrNull { it.equals(alias, ignoreCase = true) }
    }

    return null
}
