package kz.kbtu.tableview.domain.repository

import kotlinx.coroutines.flow.Flow

interface FavouritesRepository {
    val favouriteIds: Flow<Set<Int>>
    suspend fun toggleFavourite(venueId: Int)
}
