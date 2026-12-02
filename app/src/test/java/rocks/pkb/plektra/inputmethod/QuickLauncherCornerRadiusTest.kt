package rocks.pkb.plektra.inputmethod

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
import rocks.pkb.plektra.SettingsManager
import rocks.pkb.plektra.backup.BackupManager
import rocks.pkb.plektra.backup.BackupResult
import rocks.pkb.plektra.backup.RestoreManager
import rocks.pkb.plektra.backup.RestoreResult

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class QuickLauncherCornerRadiusTest {
    private val context = RuntimeEnvironment.getApplication()
    private val prefs = SettingsManager.getPreferences(context)
    private val key = SettingsManager.KEY_QUICK_LAUNCHER_CORNER_RADIUS_DP

    @Test
    fun missingPreferencePreservesBothOriginalShapes() {
        val radius = SettingsManager.getQuickLauncherCornerRadiusDp(context)
        assertEquals(16, radius)
        assertEquals(Shapes().large, quickLauncherPanelShape(radius, isCollapsedPill = false))
        assertEquals(RoundedCornerShape(28.dp), quickLauncherPanelShape(radius, isCollapsedPill = true))
    }

    @Test
    fun sliderEndpointsAndIntermediateRadiusApplyToBothShapes() {
        for ((panel, pill) in listOf(0 to 0, 8 to 14, 32 to 56)) {
            assertEquals(RoundedCornerShape(panel.dp), quickLauncherPanelShape(panel, isCollapsedPill = false))
            assertEquals(RoundedCornerShape(pill.dp), quickLauncherPanelShape(panel, isCollapsedPill = true))
        }
    }

    @Test
    fun bothWritesAndReadsClampToTheSliderRange() {
        for ((input, expected) in listOf(-1 to 0, 0 to 0, 18 to 18, 32 to 32, 33 to 32)) {
            SettingsManager.setQuickLauncherCornerRadiusDp(context, input)
            assertEquals(expected, prefs.getInt(key, -1))

            prefs.edit().putInt(key, input).apply()
            assertEquals(expected, SettingsManager.getQuickLauncherCornerRadiusDp(context))
        }
    }

    @Test
    fun backupRestoresTheSelectedRadius() = runBlocking {
        SettingsManager.setQuickLauncherCornerRadiusDp(context, 24)
        val archive = Uri.fromFile(File(context.cacheDir, "launcher-corners.zip"))
        val backup = BackupManager.createBackup(context, archive)
        assertTrue(backup.toString(), backup is BackupResult.Success)

        prefs.edit().remove(key).apply()
        assertEquals(16, SettingsManager.getQuickLauncherCornerRadiusDp(context))
        val restore = RestoreManager.restore(context, archive)
        assertTrue(restore.toString(), restore is RestoreResult.Success)
        assertEquals(24, SettingsManager.getQuickLauncherCornerRadiusDp(context))
    }
}
