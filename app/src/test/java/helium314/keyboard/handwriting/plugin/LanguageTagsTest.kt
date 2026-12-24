// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.handwriting.plugin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LanguageTagsTest {
    // names as ML Kit lists them
    private val supported = setOf(
        "en", "en-US", "en-GB", "de", "pt-BR", "zh-Hani-CN", "zh-Hani-TW", "zh-Hani-HK", "sr-Cyrl", "sr-Latn-RS",
        "mn-Cyrl", "uz-Latn", "az-Latn-AZ", "fil-Latn", "ja", "hi"
    )

    private fun match(language: String) = matchLanguageTag(language, supported)

    @Test
    fun exactRegionAndPlainLanguage() {
        assertEquals("en-GB", match("en-GB"))
        assertEquals("en-US", match("en-us"))
        assertEquals("de", match("de-AT"))
        assertEquals("ja", match("ja-JP"))
    }

    @Test
    fun chineseVariants() {
        assertEquals("zh-Hani-CN", match("zh"))
        assertEquals("zh-Hani-CN", match("zh-CN"))
        assertEquals("zh-Hani-CN", match("zh-Hans-CN"))
        assertEquals("zh-Hani-TW", match("zh-TW"))
        assertEquals("zh-Hani-TW", match("zh-Hant"))
        assertEquals("zh-Hani-HK", match("zh-Hant-HK"))
    }

    @Test
    fun languagesOnlyKnownWithAScript() {
        assertEquals("sr-Cyrl", match("sr"))
        assertEquals("sr-Cyrl", match("sr-RS"))
        assertEquals("sr-Latn-RS", match("sr-Latn"))
        assertEquals("mn-Cyrl", match("mn-MN"))
        assertEquals("fil-Latn", match("tl"))
    }

    @Test
    fun anotherScriptIsNotReadWithTheWrongModel() {
        assertNull(match("uz-Cyrl"))
        assertNull(match("az-Cyrl-AZ"))
    }

    @Test
    fun unknownLanguage() {
        assertNull(match("xx"))
        assertNull(match(""))
    }
}
