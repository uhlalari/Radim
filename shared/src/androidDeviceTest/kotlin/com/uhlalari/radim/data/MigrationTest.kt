package com.uhlalari.radim.data

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.platform.app.InstrumentationRegistry
import com.uhlalari.radim.data.local.db.RadimDatabase
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

/**
 * A migração 1 → 2 (chegada das categorias) é o ponto mais arriscado: roda no aparelho de quem
 * já usava o app. Este teste cria o banco como era na versão 1, migra e confere que nada se perdeu.
 */
class MigrationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = instrumentation,
        file = instrumentation.targetContext.getDatabasePath("migration-test.db"),
        driver = BundledSQLiteDriver(),
        databaseClass = RadimDatabase::class,
    )

    @Test
    fun version1DataSurvivesAndCategoriesWork() {
        helper.createDatabase(1).apply {
            execSQL("INSERT INTO favorites (trackId, addedAtEpochMs) VALUES ('fav', 1)")
            execSQL("INSERT INTO playlists (id, name, createdAtEpochMs) VALUES (7, 'Viagem', 1)")
            execSQL("INSERT INTO playlist_tracks (playlistId, trackId, position) VALUES (7, 'a', 0)")
            execSQL("INSERT INTO play_history (trackId, playedAtEpochMs) VALUES ('a', 5)")
            close()
        }

        val db = helper.runMigrationsAndValidate(2)

        fun count(sql: String): Long = db.prepare(sql).use { it.step(); it.getLong(0) }
        assertEquals(1, count("SELECT COUNT(*) FROM favorites WHERE trackId = 'fav'"))
        assertEquals(1, count("SELECT COUNT(*) FROM playlist_tracks WHERE playlistId = 7"))
        assertEquals(1, count("SELECT COUNT(*) FROM play_history"))

        db.execSQL("PRAGMA foreign_keys = ON") // o Room liga isso no app; na conexão crua do teste, ligamos à mão
        db.execSQL("INSERT INTO categories (id, name, icon, createdAtEpochMs) VALUES (1, 'Funk', 'juliet', 1)")
        db.execSQL("INSERT INTO category_tracks (categoryId, trackId, position) VALUES (1, 'a', 0)")
        db.execSQL("DELETE FROM categories WHERE id = 1")
        assertEquals(0, count("SELECT COUNT(*) FROM category_tracks"), "apagar categoria leva junto as ligações")
        db.close()
    }
}
