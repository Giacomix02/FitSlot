package it.univaq.grr.fitslot

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

/** L'applicazione desktop delega la creazione delle dipendenze alle singole schermate. */
fun main() {
    application {
        Window(onCloseRequest = ::exitApplication, title = "FitSlot") { App() }
    }
}
