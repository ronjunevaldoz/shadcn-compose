@file:OptIn(androidx.compose.foundation.style.ExperimentalFoundationStyleApi::class)

package io.github.ronjunevaldoz.shadcncompose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnButton
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnText
import io.github.ronjunevaldoz.shadcncompose.components.ShadcnTextStyle
import io.github.ronjunevaldoz.shadcncompose.theme.ShadcnTheme
import io.github.ronjunevaldoz.shadcncompose.theme.ShadcnThemeData
import io.github.ronjunevaldoz.shadcncompose.theme.shadcnTheme
import io.github.ronjunevaldoz.shadcncompose.tokens.ShadcnAccent
import io.github.ronjunevaldoz.shadcncompose.tokens.ShadcnBaseColor
import io.github.ronjunevaldoz.shadcncompose.tokens.ShadcnStylePreset
import io.github.ronjunevaldoz.shadcncompose.tokens.withFontFamily
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * `ShadcnTheme(colors = ..., typography = ...)` runs after the base colour, accent and
 * preset resolve: the tokens a brand sets change, every other token keeps its resolved value.
 */
class ShadcnThemeOverridesTest : ShadcnScreenshotTest() {
    private val brand = Color(0xFF005493)

    @Test
    fun colors_override_sees_the_accent_and_keeps_untouched_tokens() {
        val data =
            themeData {
                ShadcnTheme(
                    accent = ShadcnAccent.Blue,
                    isDark = false,
                    colors = { resolved ->
                        // the lambda receives the palette after the accent, not the bare base colour
                        assertEquals(ShadcnAccent.Blue.applyTo(ShadcnBaseColor.Neutral.light, dark = false), resolved)
                        resolved.copy(primary = brand, borderFocus = brand)
                    },
                    content = it,
                )
            }
        val expected = ShadcnAccent.Blue.applyTo(ShadcnBaseColor.Neutral.light, dark = false)
        assertEquals(expected.copy(primary = brand, borderFocus = brand), data.colors)
    }

    @Test
    fun typography_override_changes_family_only() {
        val data =
            themeData {
                ShadcnTheme(preset = ShadcnStylePreset.Maia, typography = {
                        t ->
                    t.withFontFamily(FontFamily.Serif)
                }, content = it)
            }
        val preset = ShadcnStylePreset.Maia.typography
        assertEquals(FontFamily.Serif, data.typography.bodyMedium.fontFamily)
        assertEquals(FontFamily.Serif, data.typography.labelMedium.fontFamily)
        assertEquals(preset.bodyMedium.fontSize, data.typography.bodyMedium.fontSize)
        assertEquals(preset.titleLarge.fontWeight, data.typography.titleLarge.fontWeight)
    }

    @Test
    fun no_overrides_matches_the_resolved_theme() {
        val data = themeData { ShadcnTheme(accent = ShadcnAccent.Rose, isDark = true, content = it) }
        assertEquals(ShadcnAccent.Rose.applyTo(ShadcnBaseColor.Neutral.dark, dark = true), data.colors)
        assertEquals(ShadcnStylePreset.Vega.typography, data.typography)
    }

    @Test
    fun brand_overrides_light() = brandSnapshot(darkTheme = false)

    @Test
    fun brand_overrides_dark() = brandSnapshot(darkTheme = true)

    private fun brandSnapshot(darkTheme: Boolean) {
        snapshot("theme_overrides_brand", darkTheme = darkTheme) {
            ShadcnTheme(
                isDark = darkTheme,
                colors = { it.copy(primary = brand, onPrimary = Color.White, borderFocus = brand) },
                typography = { it.withFontFamily(FontFamily.Serif) },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShadcnText("Brand title", style = ShadcnTextStyle.TitleSmall)
                    ShadcnText("Body copy in the override family.")
                    ShadcnButton(onClick = {}) { ShadcnText("Continue") }
                }
            }
        }
    }

    /** Composes [theme] and returns the [ShadcnThemeData] its content sees. */
    private fun themeData(theme: @Composable (content: @Composable () -> Unit) -> Unit): ShadcnThemeData {
        var captured: ShadcnThemeData? = null
        composeRule.setContent { theme { captured = shadcnTheme } }
        composeRule.waitForIdle()
        return checkNotNull(captured)
    }
}
