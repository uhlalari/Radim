package com.uhlalari.radim.data

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.platform.app.InstrumentationRegistry
import com.uhlalari.radim.data.local.db.RadimDatabase
import com.uhlalari.radim.data.repository.RoomCategoryRepository
import com.uhlalari.radim.data.repository.RoomHistoryRepository
import com.uhlalari.radim.data.repository.RoomPlaylistRepository
import com.uhlalari.radim.domain.repository.HistoryPolicy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Repositórios contra um SQLite de verdade (em memória), no aparelho. */
class RoomRepositoriesTest {
    private lateinit var db: RadimDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder<RadimDatabase>(InstrumentationRegistry.getInstrumentation().targetContext)
            .setDriver(BundledSQLiteDriver())
            .build()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun deletedCategoryComesBackWithSameIdAndOrder() = runTest {
        val repo = RoomCategoryRepository(db)
        val funk = repo.create("Funk", "juliet")
        val pop = repo.create("Pop", "🎤")
        listOf("c", "a", "b").forEach { repo.addTrack(funk, it) }

        val removed = assertNotNull(repo.delete(funk))
        assertEquals(listOf(pop), repo.observeCategories().first().map { it.id })

        repo.restore(removed)
        val all = repo.observeCategories().first()
        assertEquals(listOf(funk, pop), all.map { it.id }, "volta para o mesmo lugar na fila de bolhas")
        assertEquals(listOf("c", "a", "b"), all.first().trackIds)
    }

    @Test
    fun removedSongReturnsToItsPosition() = runTest {
        val repo = RoomCategoryRepository(db)
        val id = repo.create("Lo-fi", "🌙")
        listOf("1", "2", "3").forEach { repo.addTrack(id, it) }

        val position = assertNotNull(repo.removeTrack(id, "2"))
        assertEquals(listOf("1", "3"), repo.observeCategories().first().single().trackIds)

        repo.addTrack(id, "2", position)
        assertEquals(listOf("1", "2", "3"), repo.observeCategories().first().single().trackIds)
        assertNull(repo.removeTrack(id, "não existe"))
    }

    @Test
    fun deletedPlaylistComesBack() = runTest {
        val repo = RoomPlaylistRepository(db)
        val id = repo.create("Viagem")
        listOf("x", "y").forEach { repo.addTrack(id, it) }

        val removed = assertNotNull(repo.delete(id))
        assertTrue(repo.observePlaylists().first().isEmpty())

        repo.restore(removed)
        val back = repo.observePlaylists().first().single()
        assertEquals(id, back.id)
        assertEquals(listOf("x", "y"), back.trackIds)
    }

    @Test
    fun historyKeepsAtMostTheLimitAndDropsOldPlays() = runTest {
        val repo = RoomHistoryRepository(db)
        val now = 1_000L * 24 * 60 * 60 * 1000 // um "agora" qualquer, longe do zero
        repo.recordPlay("antiga", now - HistoryPolicy.MAX_AGE_MS - 1)
        repeat(HistoryPolicy.MAX_EVENTS + 20) { i -> repo.recordPlay("m$i", now + i) }

        assertEquals(HistoryPolicy.MAX_EVENTS, db.historyDao().count())
        val recent = repo.observeRecentlyPlayedIds(limit = 1000).first()
        assertEquals("m${HistoryPolicy.MAX_EVENTS + 19}", recent.first())
        assertTrue("antiga" !in recent)
    }
}
