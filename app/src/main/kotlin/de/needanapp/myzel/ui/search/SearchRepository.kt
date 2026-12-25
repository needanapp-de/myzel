package de.needanapp.myzel.ui.search

import androidx.core.os.LocaleListCompat
import org.fdroid.database.Repository

/** Eine Paketquelle, deren Apps sich von der Suche aus anzeigen lassen. */
data class SearchRepository(val repoId: Long, val name: String)

/**
 * Die eingeschalteten Paketquellen in ihrer Reihenfolge, ohne Archive wie in der Liste der
 * Paketquellen.
 */
fun List<Repository>.toSearchRepositories(
  localeList: LocaleListCompat = LocaleListCompat.getDefault()
): List<SearchRepository> = filter {
  it.enabled && !it.isArchiveRepo
}.map { SearchRepository(it.repoId, it.getName(localeList) ?: it.address) }
