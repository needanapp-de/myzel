package de.needanapp.myzel.ui.search

import androidx.core.os.LocaleListCompat
import io.mockk.every
import io.mockk.mockk
import kotlin.test.assertEquals
import org.fdroid.database.Repository
import org.junit.Test

internal class SearchRepositoryTest {
  private val locales = mockk<LocaleListCompat>()

  private fun repo(id: Long, name: String?, enabled: Boolean = true, archive: Boolean = false) =
    mockk<Repository> {
      every { repoId } returns id
      every { address } returns "https://example.org/$id"
      every { this@mockk.enabled } returns enabled
      every { isArchiveRepo } returns archive
      every { getName(locales) } returns name
    }

  @Test
  fun `only enabled repositories without archives in their order`() {
    val repos =
      listOf(
        repo(3, "needanapp.de"),
        repo(1, "F-Droid"),
        repo(2, "F-Droid Archive", archive = true),
        repo(4, "IzzyOnDroid", enabled = false),
      )
    assertEquals(
      listOf(SearchRepository(3, "needanapp.de"), SearchRepository(1, "F-Droid")),
      repos.toSearchRepositories(locales),
    )
  }

  @Test
  fun `a repository without a name shows its address`() {
    assertEquals(
      listOf(SearchRepository(5, "https://example.org/5")),
      listOf(repo(5, null)).toSearchRepositories(locales),
    )
  }
}
