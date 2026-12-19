package it.univaq.grr.fitslot.ui.screens.UploadCertificatoMedico

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.repository.CertificatoMedicoRepositoryImpl
import it.univaq.grr.fitslot.utils.convertMillisToDate


private val certificatoViewModelFactory = viewModelFactory {
    initializer {
        val database = AppDatabase.create()
        val certificatoDao = database.certificatoMedicoDao()
        val userDao = database.userDao()
        val certificatoRepository = CertificatoMedicoRepositoryImpl(certificatoDao, userDao)
        UploadCertificatoMedicoScreenViewModel(certificatoRepository)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadCertificatoMedicoScreen(
    navController: NavController? = null,
    viewModel: UploadCertificatoMedicoScreenViewModel = viewModel(factory = certificatoViewModelFactory),
    utente: it.univaq.grr.fitslot.domain.models.User? = null,
    apriSubito: Boolean = false,
    onChiusura: () -> Unit = {},
    onSalvato: () -> Unit = {},
) {
    var showDialog by remember(utente?.id) { mutableStateOf(apriSubito) }
    LaunchedEffect(utente?.id) { viewModel.selezionaUtente(utente) }
    if (utente == null) {
        Text("Seleziona un iscritto dalla gestione certificati.")
        return
    }

    var scadenza by remember(utente.id) { mutableStateOf<Long?>(null) }
    var selezionaData by remember(utente.id) { mutableStateOf(false) }

    fun closeDialog() {
        showDialog = false
        scadenza = null
        viewModel.resetSelections()
        onChiusura()
    }

    val launcher = rememberFilePickerLauncher(
        type = FileKitType.File("png", "jpg", "pdf"),
        onError = { viewModel.error.value = true },
    ) { file -> viewModel.onFileChange(file) }

    if (!apriSubito) FloatingActionButton(
        onClick = { showDialog = true }
    ) {
        Icon(Icons.Filled.Add, contentDescription = "Aggiungi certificato")
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { if (!viewModel.inCorso) closeDialog() },
            title = { Text("Carica certificato") },
            text = {
                Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Seleziona data di scadenza del certificato")
                    OutlinedButton(
                        onClick = { selezionaData = true },
                        enabled = !viewModel.inCorso,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(scadenza?.let { convertMillisToDate(it) } ?: "Data di scadenza")
                    }
                    OutlinedButton(
                        onClick = { launcher.launch() },
                        enabled = !viewModel.inCorso,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Carica Certificato")
                    }
                    viewModel.selectedFileName.value?.let { Text(it) }
                    if (viewModel.error.value) {
                        Text("Si è verificato un errore", color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = ::closeDialog, enabled = !viewModel.inCorso) { Text("Annulla") }
            },
            confirmButton = {
                Button(
                    enabled = !viewModel.inCorso,
                    onClick = {
                        viewModel.uploadCertificato {
                            showDialog = false
                            scadenza = null
                            viewModel.resetSelections()
                            onSalvato()
                        }
                    },
                ) { Text("Salva") }
            },
        )
    }

    if (selezionaData) {
        val stato = rememberDatePickerState(
            initialSelectedDateMillis = scadenza,
            initialDisplayMode = DisplayMode.Input,
        )
        DatePickerDialog(
            onDismissRequest = { selezionaData = false },
            confirmButton = {
                TextButton(
                    enabled = stato.selectedDateMillis != null,
                    onClick = {
                        scadenza = stato.selectedDateMillis
                        viewModel.onDateChange(scadenza)
                        selezionaData = false
                    },
                ) { Text("Conferma") }
            },
            dismissButton = {
                TextButton(onClick = { selezionaData = false }) { Text("Annulla") }
            },
        ) { DatePicker(state = stato) }
    }
}
