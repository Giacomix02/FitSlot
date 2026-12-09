package it.univaq.grr.fitslot

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import it.univaq.grr.fitslot.data.local.creaDatabase
import kotlinx.coroutines.runBlocking

/** L'applicazione desktop delega la creazione delle dipendenze alle singole schermate. */
fun main() {
    val database = creaDatabase(System.getenv("FITSLOT_DB_PATH"))
    try {
        application {
            Window(onCloseRequest = ::exitApplication, title = "FitSlot") { App() }
        }
    } finally {
        runBlocking { database.close() }
    }
}
