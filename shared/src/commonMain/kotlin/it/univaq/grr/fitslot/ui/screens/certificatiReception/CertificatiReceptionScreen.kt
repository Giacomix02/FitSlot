package it.univaq.grr.fitslot.ui.screens.certificatiReception

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import it.univaq.grr.fitslot.utils.dataInMillisecondi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import it.univaq.grr.fitslot.utils.dataScadenza
import it.univaq.grr.fitslot.domain.repository.CertificatoMedicoRepository
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.ui.screens.LogIngresso.abbonamentiViewModelFactory
import it.univaq.grr.fitslot.ui.screens.UploadCertificatoMedico.*

@Composable
fun CertificatiReceptionScreen(vm: CertificatiReceptionViewModel, repositoryCertificati: CertificatoMedicoRepository, onIndietro: () -> Unit) {
    var ricerca by remember { mutableStateOf("") }
    var iscrittoAbbonamenti by remember { mutableStateOf<User?>(null) }
    val query = ricerca.trim()
    val elenco = vm.elenco.filter {
        "${it.nome} ${it.cognome}".contains(query, ignoreCase = true) ||
            it.email.contains(query, ignoreCase = true) || it.matricola.toString().contains(query)
    }
    LazyColumn(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            TextButton(onClick = onIndietro, enabled = !vm.inCorso) { Text("Torna alla Home") }
            Text("Iscritti e certificati medici", style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(
                value = ricerca, onValueChange = { ricerca = it },
                label = { Text("Cerca per nome, email o matricola") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Row {
                Button(onClick = { vm.cerca(null) }, enabled = !vm.inCorso) { Text("Tutti gli iscritti") }
                TextButton(onClick = { vm.cerca(true) }, enabled = !vm.inCorso) { Text("Mostra scaduti") }
            }
            CampoData("Dal", vm.dal, !vm.inCorso) { vm.dal = it }
            CampoData("Al", vm.al, !vm.inCorso) { vm.al = it }
            Button(onClick = { vm.cerca(false) }, enabled = !vm.inCorso) { Text("Cerca in scadenza") }
            if (vm.inCorso) Text("Caricamento...")
            Text(vm.messaggio)
        }
        items(elenco, key = { it.id }) { iscritto ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("${iscritto.nome} ${iscritto.cognome}")
                    Text(iscritto.email)
                    Text("Scadenza: ${dataScadenza(vm.scadenze[iscritto.id]) ?: "certificato assente o data non valida"}")
                    Row {
                        TextButton(onClick = { vm.scegliIscritto(iscritto) }, enabled = !vm.inCorso) {
                            Text("Carica certificato")
                        }
                        TextButton(onClick = { iscrittoAbbonamenti = iscritto }, enabled = !vm.inCorso) {
                            Text("Gestisci abbonamenti")
                        }
                    }
                }
            }
        }
    }
    iscrittoAbbonamenti?.let { iscritto ->
        AbbonamentiIscrittoDialog(
            iscritto.id,
            onClose = { iscrittoAbbonamenti = null },
            viewModel = viewModel(factory = abbonamentiViewModelFactory)
        )
    }
    val utente = vm.utenteScelto
    if (utente != null) {
        val uploadVm = viewModel(key = "certificato-${utente.id}") {
            UploadCertificatoMedicoScreenViewModel(repositoryCertificati)
        }
        UploadCertificatoMedicoScreen(viewModel = uploadVm, utente = utente, apriSubito = true,
            onChiusura = vm::chiudiCaricamento, onSalvato = vm::certificatoSalvato)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampoData(label: String, valore: String, abilitato: Boolean, onData: (String) -> Unit) {
    var aperto by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { aperto = true }, enabled = abilitato) { Text("$label: $valore") }
    if (aperto) {
        val stato = rememberDatePickerState(initialSelectedDateMillis = dataInMillisecondi(valore))
        DatePickerDialog(onDismissRequest = { aperto = false },
            confirmButton = { TextButton(onClick = {
                dataScadenza(stato.selectedDateMillis?.toString())?.let(onData)
                aperto = false
            }, enabled = stato.selectedDateMillis != null) { Text("Conferma") } },
            dismissButton = { TextButton(onClick = { aperto = false }) { Text("Annulla") } }) {
            DatePicker(state = stato)
        }
    }
}
