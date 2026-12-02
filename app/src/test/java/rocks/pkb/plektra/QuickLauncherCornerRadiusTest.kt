package rocks.pkb.plektra

import android.net.Uri
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import rocks.pkb.plektra.backup.BackupManager
import rocks.pkb.plektra.backup.BackupResult
import rocks.pkb.plektra.backup.RestoreManager
import rocks.pkb.plektra.backup.RestoreResult
import rocks.pkb.plektra.inputmethod.quickLauncherPanelShape

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class QuickLauncherCornerRadiusTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val prefs get() = SettingsManager.getPreferences(context)
    private val key = SettingsManager.KEY_QUICK_LAUNCHER_CORNER_RADIUS_DP

    @Test
    fun missingPreferencePreservesBothOriginalLauncherShapes() {
        val radiusDp = SettingsManager.getQuickLauncherCornerRadiusDp(context)

        assertEquals(16, radiusDp)
        assertEquals(Shapes().large, quickLauncherPanelShape(radiusDp, isCollapsedPill = false))
        assertEquals(RoundedCornerShape(28.dp), quickLauncherPanelShape(radiusDp, isCollapsedPill = true))
    }

    @Test
    fun sliderEndpointsProduceSquareAndMoreRoundedPanels() {
        val range = SettingsManager.QUICK_LAUNCHER_CORNER_RADIUS_DP_RANGE

        assertEquals(RoundedCornerShape(0.dp), quickLauncherPanelShape(range.first, isCollapsedPill = false))
        assertEquals(RoundedCornerShape(0.dp), quickLauncherPanelShape(range.first, isCollapsedPill = true))
        assertEquals(RoundedCornerShape(32.dp), quickLauncherPanelShape(range.last, isCollapsedPill = false))
    }

    @Test
    fun setterPersistsRadiusAndClampsBeforeSaving() {
        for ((input, expected) in listOf(24 to 24, -1 to 0, 100 to 32)) {
            SettingsManager.setQuickLauncherCornerRadiusDp(context, input)

            assertEquals(expected, prefs.getInt(key, -1))
            assertEquals(expected, SettingsManager.getQuickLauncherCornerRadiusDp(context))
        }
    }

    @Test
    fun getterClampsOutOfRangeStoredValues() {
        for ((stored, expected) in listOf(-1 to 0, 100 to 32)) {
            prefs.edit().putInt(key, stored).apply()

            assertEquals(expected, SettingsManager.getQuickLauncherCornerRadiusDp(context))
        }
    }

    @Test
    fun backupRestoresSavedCornerRadius() = runBlocking {
        SettingsManager.setQuickLauncherCornerRadiusDp(context, 24)
        val archive = Uri.fromFile(File(context.cacheDir, "quick-launcher-corner-radius.zip"))
        assertTrue(BackupManager.createBackup(context, archive) is BackupResult.Success)

        prefs.edit().remove(key).apply()
        assertEquals(16, SettingsManager.getQuickLauncherCornerRadiusDp(context))
        assertTrue(RestoreManager.restore(context, archive) is RestoreResult.Success)
        assertEquals(24, SettingsManager.getQuickLauncherCornerRadiusDp(context))
    }

    @Test
    fun settingsSearchFindsCornerRadiusInLauncherAppearance() {
        val result = SettingLinkRegistry.search(context, "corner radius")
            .single { it.id == "quick_launcher.corner_radius" }

        assertEquals(R.string.quick_launcher_corner_radius_title, result.titleRes)
        assertEquals(SettingsDestination.Customization, result.route.destination)
        assertEquals("launcher_shortcut_cosmetic", result.route.customizationDestination)
    }
}
