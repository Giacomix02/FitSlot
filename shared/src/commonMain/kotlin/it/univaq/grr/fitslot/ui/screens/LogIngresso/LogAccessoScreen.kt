package it.univaq.grr.fitslot.ui.screens.LogIngresso

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.domain.models.AccessoServizio
import it.univaq.grr.fitslot.data.repository.ReceptionRepository
import it.univaq.grr.fitslot.utils.GestioneUserLocalStorage
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.repository.CertificatoMedicoRepositoryImpl
import it.univaq.grr.fitslot.data.repository.LogAccessoRepositoryImpl
import it.univaq.grr.fitslot.data.repository.UserRepositoryImpl
import it.univaq.grr.fitslot.ui.components.DropDownSelector
import it.univaq.grr.fitslot.ui.components.VisualizzazioneCertificatoMedico
import it.univaq.grr.fitslot.ui.navigator.Screens
import it.univaq.grr.fitslot.utils.MediaStorage

private val logAccessoViewModelFactory = viewModelFactory {
    initializer {
        val database = AppDatabase.create()
        val accessoDao = database.logAccessoDao()
        val userDao = database.userDao()
        val certificatoMedicoDAO = database.certificatoMedicoDao()
        val logAccessoRepository = LogAccessoRepositoryImpl(accessoDao)
        val userRepository = UserRepositoryImpl(userDao)
        val certificatoMedicoRepository = CertificatoMedicoRepositoryImpl(certificatoMedicoDAO, userDao)
        LogAccessoViewModel(MediaStorage(), logAccessoRepository, userRepository, certificatoMedicoRepository, ReceptionRepository(database))
    }
}

internal val abbonamentiViewModelFactory = viewModelFactory {
    initializer { AbbonamentiIscrittoViewModel(ReceptionRepository(AppDatabase.create())) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogAccessoScreen(
    navController: NavController,
    wide: Boolean,
    viewModel: LogAccessoViewModel = viewModel(factory = logAccessoViewModelFactory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val iscritto = viewModel.selectedUser.value
    val reception = GestioneUserLocalStorage.controllaUserRole(Ruolo.RECEPIONIST)
    val certificatoVerificato = iscritto != null && uiState.certificatoUtenteId == iscritto.id
    val certificatoValido = certificatoVerificato && uiState.isCertificatoValido
    var accessoServizio by remember(iscritto?.id) { mutableStateOf<AccessoServizio?>(null) }
    var servizioDaVerificare by remember(iscritto?.id) { mutableStateOf(false) }
    var abbonamentoAttivo by remember(iscritto?.id) { mutableStateOf<Boolean?>(null) }
    val puoRegistrare = certificatoValido && (!reception || abbonamentoAttivo == true) &&
        (!servizioDaVerificare || accessoServizio != null)

    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 900.dp).fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Registrazione accesso", style = MaterialTheme.typography.headlineMedium)
            DropDownSelector(
                modifier = Modifier.fillMaxWidth(),
                searchable = true,
                isRequired = true,
                label = "Matricola",
                items = viewModel.iscritti.toList(),
                itemLabel = { "${it.matricola} – ${it.nome} ${it.cognome}" },
                searchFilter = { user, query ->
                    user.matricola.toString().contains(query.trim().substringBefore(' '))
                },
                onSearchQueryChanged = { viewModel.onMatricolaChanged() },
                onItemSelected = { user ->
                    viewModel.onUserSelected(user)
                    viewModel.bringUpCertificato()
                },
                selectedItem = iscritto,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (puoRegistrare) logIngresso(viewModel, navController, accessoServizio)
                }),
            )

            if (iscritto != null) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    maxItemsInEachRow = if (wide) 2 else 1,
                ) {
                    if (reception) {
                        RiquadroAccesso("Abbonamento", Icons.Default.CardMembership, Modifier.weight(1f)) {
                            key(iscritto.id) {
                                VerificaAccesso(
                                    utente = iscritto.id,
                                    viewModel = viewModel(factory = abbonamentiViewModelFactory),
                                    onServizioSelezionato = { selezionato ->
                                        servizioDaVerificare = selezionato
                                        accessoServizio = null
                                    },
                                    onAbbonamentoAttivo = { abbonamentoAttivo = it },
                                    onAccessoVerificato = { accessoServizio = it },
                                )
                            }
                        }
                    }

                    RiquadroAccesso("Certificato medico", Icons.Default.MedicalServices, Modifier.weight(1f)) {
                        Text(
                            when {
                                !certificatoVerificato -> "Verifica in corso…"
                                uiState.certificatoScadenza == null -> "Non presente"
                                certificatoValido -> "Valido"
                                else -> "Scaduto"
                            },
                        )
                        if (uiState.showCertificato && uiState.certificatoImage != null) {
                            VisualizzazioneCertificatoMedico(
                                uiState.certificatoImage, uiState.certificatoScadenza, !certificatoValido,
                            )
                        } else {
                            uiState.certificatoScadenza?.let { Text("Data di scadenza: $it") }
                        }
                    }
                }

                val motivoBlocco = when {
                    viewModel.error -> viewModel.textErrore
                    !certificatoVerificato || (reception && abbonamentoAttivo == null) -> null
                    !certificatoValido && abbonamentoAttivo == false -> "Verifica abbonamento e certificato medico."
                    !certificatoValido -> "Serve un certificato medico valido."
                    abbonamentoAttivo == false -> "Serve un abbonamento attivo."
                    servizioDaVerificare && accessoServizio == null -> "Verifica l’accesso al servizio selezionato."
                    else -> null
                }
                if (motivoBlocco != null) AvvisoAccesso(motivoBlocco)
            }

            Button(
                onClick = {
                    logIngresso(viewModel, navController, accessoServizio)
                    viewModel.setShowCertificato(false)
                },
                modifier = if (wide) Modifier else Modifier.fillMaxWidth(),
                enabled = puoRegistrare,
            ) {
                Text("Registra ingresso")
            }
        }
    }
}

@Composable
private fun RiquadroAccesso(
    titolo: String,
    icona: ImageVector,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val colori = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        color = colori.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, colori.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icona, contentDescription = null, tint = colori.primary)
                Text(titolo, style = MaterialTheme.typography.titleMedium)
            }
            content()
        }
    }
}

@Composable
private fun AvvisoAccesso(motivo: String) {
    Surface(
        color = Color(0xFFFFE6B8),
        contentColor = Color(0xFF653A00),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Warning, contentDescription = null)
            Column {
                Text("Ingresso non disponibile", style = MaterialTheme.typography.titleMedium)
                Text(motivo, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun logIngresso(
    viewModel: LogAccessoViewModel,
    navController: NavController,
    accesso: AccessoServizio?
) {
    viewModel.onLog(
        accesso = accesso,
        onSuccess = {
            navController.navigate(Screens.Home)
        }
    )
}
