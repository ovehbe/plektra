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
import rocks.pkb.plektra.SettingLinkRegistry
import rocks.pkb.plektra.SettingsDestination
import rocks.pkb.plektra.SettingsManager
import rocks.pkb.plektra.backup.BackupManager
import rocks.pkb.plektra.backup.BackupResult
import rocks.pkb.plektra.backup.RestoreManager
import rocks.pkb.plektra.backup.RestoreResult

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "de")
class QuickLauncherCornerRadiusTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val prefs = SettingsManager.getPreferences(context)
    private val preferenceKey = "quick_launcher_corner_radius_dp"

    @Before
    fun clearPreferences() {
        prefs.edit().clear().commit()
    }

    @Test
    fun missingPreferencePreservesExpandedAndCollapsedShapes() {
        val radiusDp = SettingsManager.getQuickLauncherCornerRadiusDp(context)

        assertEquals(16, radiusDp)
        assertEquals(Shapes().large, quickLauncherPanelShape(radiusDp, isCollapsedPill = false))
        assertEquals(RoundedCornerShape(28.dp), quickLauncherPanelShape(radiusDp, isCollapsedPill = true))
    }

    @Test
    fun customRadiusRoundsTheExpandedPanelAndScalesTheCollapsedPill() {
        SettingsManager.setQuickLauncherCornerRadiusDp(context, 8)
        val radiusDp = SettingsManager.getQuickLauncherCornerRadiusDp(context)

        assertEquals(8, prefs.getInt(preferenceKey, -1))
        assertEquals(RoundedCornerShape(8.dp), quickLauncherPanelShape(radiusDp, isCollapsedPill = false))
        assertEquals(RoundedCornerShape(14.dp), quickLauncherPanelShape(radiusDp, isCollapsedPill = true))
    }

    @Test
    fun writesClampToTheSliderLimits() {
        SettingsManager.setQuickLauncherCornerRadiusDp(context, -4)
        assertEquals(0, prefs.getInt(preferenceKey, -1))
        val minimum = SettingsManager.getQuickLauncherCornerRadiusDp(context)
        assertEquals(RoundedCornerShape(0.dp), quickLauncherPanelShape(minimum, isCollapsedPill = false))
        assertEquals(RoundedCornerShape(0.dp), quickLauncherPanelShape(minimum, isCollapsedPill = true))

        SettingsManager.setQuickLauncherCornerRadiusDp(context, 99)
        assertEquals(40, prefs.getInt(preferenceKey, -1))
        val maximum = SettingsManager.getQuickLauncherCornerRadiusDp(context)
        assertEquals(RoundedCornerShape(40.dp), quickLauncherPanelShape(maximum, isCollapsedPill = false))
    }

    @Test
    fun readsClampStoredValuesOutsideTheSliderLimits() {
        prefs.edit().putInt(preferenceKey, -4).commit()
        assertEquals(0, SettingsManager.getQuickLauncherCornerRadiusDp(context))

        prefs.edit().putInt(preferenceKey, 99).commit()
        assertEquals(40, SettingsManager.getQuickLauncherCornerRadiusDp(context))
    }

    @Test
    fun backupRestoresTheSelectedRadius() = runBlocking {
        SettingsManager.setQuickLauncherCornerRadiusDp(context, 32)
        val archive = Uri.fromFile(File(context.cacheDir, "quick-launcher-corner-radius.zip"))
        val backup = BackupManager.createBackup(context, archive)
        assertTrue(backup.toString(), backup is BackupResult.Success)

        prefs.edit().remove(preferenceKey).commit()
        assertEquals(16, SettingsManager.getQuickLauncherCornerRadiusDp(context))

        val restore = RestoreManager.restore(context, archive)
        assertTrue(restore.toString(), restore is RestoreResult.Success)
        assertEquals(32, SettingsManager.getQuickLauncherCornerRadiusDp(context))
    }

    @Test
    fun localizedSettingsSearchLinksToQuickLauncherAppearance() {
        val entry = SettingLinkRegistry.search(context, "Eckenradius")
            .single { it.id == "quick_launcher.corner_radius" }

        assertEquals(SettingsDestination.Customization, entry.route.destination)
        assertEquals("launcher_shortcut_cosmetic", entry.route.customizationDestination)
    }
}
