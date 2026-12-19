package it.univaq.grr.fitslot.ui.screens.certificatiReception

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import it.univaq.grr.fitslot.utils.dataInMillisecondi
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import it.univaq.grr.fitslot.utils.dataOggi
import it.univaq.grr.fitslot.utils.dataScadenza
import it.univaq.grr.fitslot.domain.repository.CertificatoMedicoRepository
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.ui.screens.LogIngresso.abbonamentiViewModelFactory
import it.univaq.grr.fitslot.ui.screens.UploadCertificatoMedico.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CertificatiReceptionScreen(vm: CertificatiReceptionViewModel, repositoryCertificati: CertificatoMedicoRepository, onIndietro: () -> Unit) {
    var ricerca by remember { mutableStateOf("") }
    var iscrittoAbbonamenti by remember { mutableStateOf<User?>(null) }
    val query = ricerca.trim()
    val elenco = vm.elenco.filter {
        "${it.nome} ${it.cognome}".contains(query, ignoreCase = true) ||
            it.email.contains(query, ignoreCase = true) || it.matricola.toString().contains(query)
    }
    val oggi = dataOggi()

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val largo = maxWidth >= 520.dp

        LazyColumn(
            modifier = Modifier.widthIn(max = 920.dp).fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onIndietro, enabled = !vm.inCorso) { Text("Torna alla Home") }
                    Text("Iscritti e certificati medici", style = MaterialTheme.typography.headlineMedium)
                    OutlinedTextField(
                        value = ricerca,
                        onValueChange = { ricerca = it },
                        label = { Text("Cerca per nome, email o matricola") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.cerca(null) }, enabled = !vm.inCorso) { Text("Tutti gli iscritti") }
                        TextButton(onClick = { vm.cerca(true) }, enabled = !vm.inCorso) { Text("Mostra scaduti") }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CampoData("Dal", vm.dal, !vm.inCorso) { vm.dal = it }
                        CampoData("Al", vm.al, !vm.inCorso) { vm.al = it }
                        OutlinedButton(onClick = { vm.cerca(false) }, enabled = !vm.inCorso) {
                            Text("Cerca in scadenza")
                        }
                    }
                    if (vm.inCorso) Text("Caricamento...")
                    if (vm.messaggio.isNotBlank()) Text(vm.messaggio)
                    if (query.isNotEmpty() && elenco.isEmpty() && !vm.inCorso && vm.messaggio.isBlank()) {
                        Text("Nessun iscritto corrisponde alla ricerca.")
                    }
                }
            }
            items(elenco, key = { it.id }) { iscritto ->
                SchedaIscritto(
                    iscritto = iscritto,
                    scadenzaRegistrata = vm.scadenze[iscritto.id],
                    oggi = oggi,
                    largo = largo,
                    abilitato = !vm.inCorso,
                    onCarica = { vm.scegliIscritto(iscritto) },
                    onAbbonamenti = { iscrittoAbbonamenti = iscritto },
                )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SchedaIscritto(
    iscritto: User,
    scadenzaRegistrata: String?,
    oggi: String,
    largo: Boolean,
    abilitato: Boolean,
    onCarica: () -> Unit,
    onAbbonamenti: () -> Unit,
) {
    val scadenza = dataScadenza(scadenzaRegistrata)
    val stato = when {
        scadenzaRegistrata == null -> "Certificato assente"
        scadenza == null -> "Data di scadenza non valida"
        scadenza < oggi -> "Certificato scaduto"
        else -> "Certificato valido"
    }
    val valido = scadenza != null && scadenza >= oggi
    val colori = MaterialTheme.colorScheme

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(containerColor = colori.surface),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = if (largo) 2 else 1,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = colori.primary)
                    Text("${iscritto.nome} ${iscritto.cognome}", style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    "Matricola: ${iscritto.matricola} · ${iscritto.email}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colori.onSurfaceVariant,
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (valido) colori.primaryContainer else colori.errorContainer,
                    contentColor = if (valido) colori.onPrimaryContainer else colori.onErrorContainer,
                ) {
                    Text(stato, Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
                scadenza?.let { Text("Scadenza: $it", style = MaterialTheme.typography.bodySmall) }
            }
            Column(if (largo) Modifier.width(205.dp) else Modifier.fillMaxWidth()) {
                Button(onClick = onCarica, enabled = abilitato, modifier = Modifier.fillMaxWidth()) {
                    Text("Carica certificato")
                }
                OutlinedButton(onClick = onAbbonamenti, enabled = abilitato, modifier = Modifier.fillMaxWidth()) {
                    Text("Gestisci abbonamenti")
                }
            }
        }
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
