package org.fdroid.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider.getApplicationContext
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.fdroid.test.VerifierConstants.CERTIFICATE
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Myzel: Seit F-Droid die Startdaten (die mitgelieferten Paketquellen) im onCreate-Callback der
 * Datenbank einfügt statt beim Bauen, muss sichergestellt sein, dass sie in eine neue Datenbank
 * genau einmal kommen, und zwar erst bei der ersten Abfrage, nicht schon beim Bauen.
 */
@RunWith(AndroidJUnit4::class)
internal class FDroidFixtureCallbackTest {

  private val context: Context = getApplicationContext()
  private val dbName = "fixture_test_db"

  @After
  fun deleteDb() {
    context.deleteDatabase(dbName)
  }

  private fun openDb(fixture: FDroidFixture): FDroidDatabaseInt =
    Room.databaseBuilder(context, FDroidDatabaseInt::class.java, dbName)
      .addCallback(FDroidFixtureCallback(context, dbName, fixture))
      .build()

  @Test
  fun fixtureRunsOnceWhenTheDbIsCreated() =
    runBlocking(Dispatchers.IO) {
      var runs = 0
      val fixture = FDroidFixture { db ->
        runs++
        db
          .getRepositoryDao()
          .insert(
            InitialRepository(
              name = "Test",
              address = "https://example.org/fdroid/repo",
              description = "",
              certificate = CERTIFICATE,
              version = 1,
              enabled = true,
            )
          )
      }

      val db1 = openDb(fixture)
      // erst die erste Abfrage öffnet die Datenbank, nicht das Bauen
      assertEquals(0, runs)
      val addresses = db1.getRepositoryDao().getRepositories().map { it.address }
      assertEquals(listOf("https://example.org/fdroid/repo"), addresses)
      assertEquals(1, runs)
      db1.close()

      // eine bestehende Datenbank bekommt die Startdaten nicht noch einmal
      val db2 = openDb(fixture)
      assertEquals(1, db2.getRepositoryDao().getRepositories().size)
      assertEquals(1, runs)
      db2.close()
    }
}
