package io.github.ronjunevaldoz.shadcncompose.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import io.github.ronjunevaldoz.shadcncompose.theme.ShadcnTheme
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.Rule

/**
 * Verifies [ShadcnModalOverlay] paints a `bg-black/50` scrim in both light and dark themes
 * instead of `onSurface` (which is near-white in dark mode and washes out the backdrop).
 */
class ShadcnModalOverlayTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun dark_theme_scrim_is_black_not_on_surface() {
        val scrimPixel = captureCornerScrimPixel(darkTheme = true, backdrop = Color(0xFF18181B))
        assertTrue(
            scrimPixel.red < 0.1f && scrimPixel.green < 0.1f && scrimPixel.blue < 0.1f,
            "Expected dark scrim to stay dark over a dark backdrop, got $scrimPixel",
        )
    }

    @Test
    fun light_theme_scrim_dims_backdrop_toward_black() {
        val scrimPixel = captureCornerScrimPixel(darkTheme = false, backdrop = Color.White)
        assertTrue(
            scrimPixel.red in 0.45f..0.55f && scrimPixel.green in 0.45f..0.55f && scrimPixel.blue in 0.45f..0.55f,
            "Expected light scrim to dim white to ~50% gray, got $scrimPixel",
        )
    }

    private fun captureCornerScrimPixel(
        darkTheme: Boolean,
        backdrop: Color,
    ): Color {
        composeRule.setContent {
            ShadcnTheme(isDark = darkTheme) {
                Box(modifier = Modifier.fillMaxSize().background(backdrop)) {
                    ShadcnModalOverlay(visible = true, onDismissRequest = {}) {
                        Box(modifier = Modifier.size(16.dp).background(Color.White))
                    }
                }
            }
        }
        composeRule.waitForIdle()
        val roots = composeRule.onAllNodes(isRoot())
        val image = roots[roots.fetchSemanticsNodes().lastIndex].captureToImage()
        return image.toPixelMap()[4, 4]
    }
}
