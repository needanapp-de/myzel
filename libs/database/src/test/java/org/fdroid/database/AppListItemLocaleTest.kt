package org.fdroid.database

import android.content.pm.PackageInfo
import androidx.core.os.LocaleListCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.fdroid.test.TestRepoUtils.getRandomRepo
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Myzel: Meine Apps zeigt die installierten Apps als [AppListItem]. Der Name darf nicht aus dem
 * Zwischenspeicher `localizedName` kommen, der in der Sprache beim Laden der Paketquelle bleibt,
 * sondern muss mit [AppListItem.getName] der aktuellen Sprache folgen.
 */
@Suppress("DEPRECATION")
@RunWith(AndroidJUnit4::class)
internal class AppListItemLocaleTest : AppTest() {

  private val german = LocaleListCompat.forLanguageTags("de-DE")
  private val english = LocaleListCompat.forLanguageTags("en-US")

  @Test
  fun installedAppNameFollowsTheCurrentLanguage() =
    runBlocking<Unit> {
      val app =
        app1.copy(
          name = mapOf("de-DE" to "Kalender", "en-US" to "Calendar"),
          summary = mapOf("de-DE" to "Termine im Blick", "en-US" to "Keep track of events"),
        )
      val repoId = repoDao.insertOrReplace(getRandomRepo())
      // die Paketquelle wurde geladen, als das Gerät auf Deutsch stand
      appDao.insert(repoId, packageName1, app, german)
      val installed =
        mapOf(
          packageName1 to
            PackageInfo().apply {
              packageName = packageName1
              versionName = "1.0"
            }
        )

      val item = appDao.getInstalledAppListItems(installed).first().single()

      // der Zwischenspeicher bleibt Deutsch, auch wenn inzwischen Englisch eingestellt ist
      assertEquals("Kalender", item.name)
      assertEquals("Calendar", item.getName(english))
      assertEquals("Keep track of events", item.getSummary(english))
      assertEquals("Kalender", item.getName(german))
      assertEquals("Termine im Blick", item.getSummary(german))
    }
}
