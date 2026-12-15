package com.uhlalari.radim.domain.repository

import com.uhlalari.radim.domain.model.Category
import com.uhlalari.radim.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

/** O que é da pessoa (favoritas, playlists, histórico) e fica guardado no aparelho. */
interface FavoritesRepository {
    fun observeFavoriteIds(): Flow<Set<String>>
    suspend fun setFavorite(trackId: String, favorite: Boolean)
}

interface PlaylistRepository {
    fun observePlaylists(): Flow<List<Playlist>>
    suspend fun create(name: String): Long
    suspend fun rename(playlistId: Long, name: String)
    /** Apaga e devolve como ela era, para o "Desfazer". */
    suspend fun delete(playlistId: Long): Playlist?
    /** Recria uma playlist apagada, com o mesmo id e as músicas na mesma ordem. */
    suspend fun restore(playlist: Playlist)
    /** [position] nula coloca no fim; com valor, devolve a música ao lugar de antes. */
    suspend fun addTrack(playlistId: Long, trackId: String, position: Int? = null)
    /** Tira a música e devolve a posição que ela ocupava. */
    suspend fun removeTrack(playlistId: Long, trackId: String): Int?
}

interface HistoryRepository {
    /** Músicas tocadas, da mais recente para a mais antiga, sem repetir. */
    fun observeRecentlyPlayedIds(limit: Int): Flow<List<String>>
    /** Registra a reprodução e já limpa o que é velho demais (ver [HistoryPolicy]). */
    suspend fun recordPlay(trackId: String, playedAtEpochMs: Long)
}

/** O histórico não cresce para sempre: guarda no máximo [MAX_EVENTS] reproduções dos últimos [MAX_AGE_DAYS] dias. */
object HistoryPolicy {
    const val MAX_EVENTS = 500
    const val MAX_AGE_DAYS = 90
    const val MAX_AGE_MS = MAX_AGE_DAYS * 24L * 60 * 60 * 1000
}

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    suspend fun create(name: String, icon: String): Long
    suspend fun update(categoryId: Long, name: String, icon: String)
    /** Apaga e devolve como ela era, para o "Desfazer". */
    suspend fun delete(categoryId: Long): Category?
    /** Recria uma categoria apagada, com o mesmo id e as músicas na mesma ordem. */
    suspend fun restore(category: Category)
    /** [position] nula coloca no fim; com valor, devolve a música ao lugar de antes. */
    suspend fun addTrack(categoryId: Long, trackId: String, position: Int? = null)
    /** Tira a música e devolve a posição que ela ocupava. */
    suspend fun removeTrack(categoryId: Long, trackId: String): Int?
}
