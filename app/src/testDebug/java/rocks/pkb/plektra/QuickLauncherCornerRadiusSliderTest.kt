package rocks.pkb.plektra

import android.content.Intent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class QuickLauncherCornerRadiusSliderTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test
    fun searchOpensAppearanceWhereTheSliderDisplaysAndSavesTheRadius() {
        val context = RuntimeEnvironment.getApplication()
        val title = context.getString(R.string.quick_launcher_corner_radius_title)
        val entry = SettingLinkRegistry.search(context, title).single { it.id == "quick_launcher.corner_radius" }
        val intent = Intent(context, SettingsActivity::class.java).putSettingsPage(entry.route.toSettingsPage())

        ActivityScenario.launch<SettingsActivity>(intent).use {
            compose.onNodeWithText(context.getString(R.string.quick_launcher_width_title)).assertExists()
            compose.onNodeWithText(context.getString(R.string.quick_launcher_corner_radius_value, 16)).assertExists()
            val slider = compose.onNodeWithContentDescription(title).performScrollTo()
            for (radius in listOf(0, 32, 8)) {
                slider.performSemanticsAction(SemanticsActions.SetProgress) { setProgress ->
                    setProgress(radius.toFloat())
                }
                compose.onNodeWithText(context.getString(R.string.quick_launcher_corner_radius_value, radius)).assertExists()
                assertEquals(radius, SettingsManager.getQuickLauncherCornerRadiusDp(context))
            }
        }
    }
}
