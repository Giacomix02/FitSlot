package it.univaq.grr.fitslot

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import it.univaq.grr.fitslot.domain.repository.CatalogoRepository
import it.univaq.grr.fitslot.domain.repository.SalaRepository
import it.univaq.grr.fitslot.utils.controlloScadenzaCertificatoIscritto


/** Ogni schermata crea le proprie dipendenze, la navigazione resta leggera. */
@Composable
fun App() {

    LaunchedEffect(Unit){
        controlloScadenzaCertificatoIscritto()
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Navigation { }
        }
    }
}
