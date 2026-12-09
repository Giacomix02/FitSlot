package it.univaq.grr.fitslot.unitTest

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.local.AppDatabaseConstructor
import kotlinx.coroutines.Dispatchers
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull

fun creaDbInMemoria(): AppDatabase {

    return Room.inMemoryDatabaseBuilder<AppDatabase>(
        factory = { AppDatabaseConstructor.initialize() }
    )
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}

open class DatabaseTest {

    var database: AppDatabase? = null

    @BeforeTest
    fun creaDbPerTesting() {
        database = creaDbInMemoria()
    }

    @AfterTest
    fun resettaDbPerTesting() {
        database?.close()
    }

    @Test
    fun `test creazione vero db`() {
        assertNotNull(AppDatabase.create(), "actual database non viene creato")
    }

    fun <T> testDao(dao: T, type: String) {
        assertNotNull(dao, "DAO ${type} non viene istanziato")
    }

}