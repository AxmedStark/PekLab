package az.pekstudios.peklab

import android.app.Application
import android.content.pm.ApplicationInfo
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BackupTest {

    /** Android's backup would upload the app's data, and with it the names of the user's files. */
    @Test
    fun `nothing about the user's files is uploaded to a backup`() {
        val app = ApplicationProvider.getApplicationContext<Application>().applicationInfo

        assertThat(app.flags and ApplicationInfo.FLAG_ALLOW_BACKUP).isEqualTo(0)
    }
}
