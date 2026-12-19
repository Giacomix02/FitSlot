package it.univaq.grr.fitslot.ui.screens.certificatoMedico

import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.local.LocalStorage
import it.univaq.grr.fitslot.data.repository.CertificatoMedicoRepositoryImpl
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.utils.immagineCertificato
import it.univaq.grr.fitslot.utils.dataOggi
import it.univaq.grr.fitslot.ui.components.VisualizzazioneCertificatoMedico

@Composable
fun CertificatoMedicoScreen(navController: NavController,
    viewModel: CertificatoMedicoViewModel = viewModel {
        CertificatoMedicoViewModel(CertificatoMedicoRepositoryImpl(AppDatabase.create().certificatoMedicoDao(), AppDatabase.create().userDao()))
    }) {
    val utente = LocalStorage.getAll()["user"] as? User
    LaunchedEffect(utente?.id) {
        if (utente?.ruolo == Ruolo.ISCRITTO) viewModel.carica(utente)
    }
    val immagine = remember(viewModel.documento) {
        val bytes = viewModel.documento
        if (bytes == null || viewModel.percorso.endsWith(".pdf", true)) null
        else immagineCertificato(bytes)
    }
    Column(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.widthIn(max = 680.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextButton(onClick = { navController.popBackStack() }) { Text("Torna alla Home") }
            Text("Il mio certificato medico", style = MaterialTheme.typography.headlineMedium)

            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        Icons.Default.MedicalServices, null, Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    when {
                        utente?.ruolo != Ruolo.ISCRITTO -> Text("Accesso riservato all'iscritto.")
                        viewModel.inCorso -> Text("Caricamento...")
                        else -> {
                            if (viewModel.messaggio.isNotEmpty()) Text(viewModel.messaggio)
                            if (!viewModel.presente && viewModel.messaggio.isEmpty()) {
                                Text("Certificato assente", style = MaterialTheme.typography.titleLarge)
                                Text("Il tuo certificato medico non è presente nel sistema.")
                            }
                            if (viewModel.presente) {
                                val scadenza = viewModel.scadenza
                                val oggi = dataOggi()
                                if (certificatoInScadenza(scadenza, oggi)) {
                                    Text("Attenzione: il tuo certificato medico scade entro 20 giorni.")
                                }
                                VisualizzazioneCertificatoMedico(immagine, scadenza, scadenza != null && scadenza < oggi)
                            }
                            Button(onClick = { viewModel.carica(utente) }) { Text("Ricarica") }
                        }
                    }
                }
            }
        }
    }
}
