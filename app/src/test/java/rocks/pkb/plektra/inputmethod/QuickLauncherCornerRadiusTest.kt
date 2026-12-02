package rocks.pkb.plektra.inputmethod

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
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
    private lateinit var context: Context
    private val prefs get() = SettingsManager.getPreferences(context)
    private val key = SettingsManager.KEY_QUICK_LAUNCHER_CORNER_RADIUS_DP

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        prefs.edit().clear().commit()
    }

    @Test
    fun defaultPreservesBothOriginalPanelShapes() {
        val radius = SettingsManager.getQuickLauncherCornerRadiusDp(context)
        assertEquals(16, radius)
        assertEquals(Shapes().large, quickLauncherPanelShape(radius, isCollapsedPill = false))
        assertEquals(RoundedCornerShape(28.dp), quickLauncherPanelShape(radius, isCollapsedPill = true))
    }

    @Test
    fun sliderExtremesApplyToBothPanelShapes() {
        for (collapsed in listOf(false, true)) {
            assertEquals(RoundedCornerShape(0.dp), quickLauncherPanelShape(0, collapsed))
        }
        assertEquals(RoundedCornerShape(32.dp), quickLauncherPanelShape(32, isCollapsedPill = false))
        assertEquals(RoundedCornerShape(56.dp), quickLauncherPanelShape(32, isCollapsedPill = true))
    }

    @Test
    fun outOfRangeValuesAreClampedOnWriteAndRead() {
        for ((input, expected) in listOf(-1 to 0, 33 to 32)) {
            SettingsManager.setQuickLauncherCornerRadiusDp(context, input)
            assertEquals(expected, prefs.getInt(key, -1))
            prefs.edit().putInt(key, input).commit()
            assertEquals(expected, SettingsManager.getQuickLauncherCornerRadiusDp(context))
        }
    }

    @Test
    fun savedRadiusSurvivesBackupAndRestore() = runBlocking {
        SettingsManager.setQuickLauncherCornerRadiusDp(context, 24)
        assertEquals(24, prefs.getInt(key, -1))
        val zip = Uri.fromFile(File(context.cacheDir, "launcher-radius.zip"))
        val backup = BackupManager.createBackup(context, zip)
        assertTrue(backup.toString(), backup is BackupResult.Success)

        prefs.edit().clear().commit()
        assertEquals(16, SettingsManager.getQuickLauncherCornerRadiusDp(context))
        val restore = RestoreManager.restore(context, zip)
        assertTrue(restore.toString(), restore is RestoreResult.Success)
        assertEquals(24, SettingsManager.getQuickLauncherCornerRadiusDp(context))
    }
}
