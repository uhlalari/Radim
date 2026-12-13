package com.uhlalari.radim.data.local.db

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

fun createRadimDatabase(context: Context): RadimDatabase {
    val appContext = context.applicationContext
    return Room.databaseBuilder<RadimDatabase>(
        context = appContext,
        name = appContext.getDatabasePath("radim.db").absolutePath,
    )
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
