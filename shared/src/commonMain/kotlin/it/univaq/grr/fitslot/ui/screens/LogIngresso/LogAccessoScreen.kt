package it.univaq.grr.fitslot.ui.screens.LogIngresso

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.domain.models.AccessoServizio
import it.univaq.grr.fitslot.data.repository.ReceptionRepository
import it.univaq.grr.fitslot.utils.GestioneUserLocalStorage
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

@Composable
fun LogAccessoScreen(
    navController: NavController,
    viewModel: LogAccessoViewModel = viewModel(factory = logAccessoViewModelFactory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val iscritto = viewModel.selectedUser.value
    var accessoServizio by remember(iscritto?.id) { mutableStateOf<AccessoServizio?>(null) }
    val certificatoValido = iscritto != null && uiState.certificatoUtenteId == iscritto.id && uiState.isCertificatoValido
    var servizioDaVerificare by remember(iscritto?.id) { mutableStateOf(false) }
    val reception = GestioneUserLocalStorage.controllaUserRole(Ruolo.RECEPIONIST)
    var abbonamentoAttivo by remember(iscritto?.id) { mutableStateOf(false) }
    val puoRegistrare = certificatoValido && (!reception || abbonamentoAttivo) &&
        (!servizioDaVerificare || accessoServizio != null)
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)

    ) {
        Text("Le matricole iniziano da 1000")
        DropDownSelector(
            modifier = Modifier.fillMaxWidth(0.6f),
            searchable = true,
            isRequired = true,
            label = "Seleziona la matricola",
            items = viewModel.iscritti,
            itemLabel = { user ->
                user.matricola.toString()
            },
            customItemContent = { user ->
                Text(text = "${user.matricola} - ${user.nome} ${user.cognome}")
            },
            searchFilter = { user, query ->
                user.matricola.toString().contains(query.trim())
            },
            onSearchQueryChanged = {
                viewModel.onMatricolaChanged()
            },
            onItemSelected = { user ->
                viewModel.onUserSelected(user)
                viewModel.bringUpCertificato()
            },
            selectedItem = viewModel.selectedUser.value,
            errorMessage = if (viewModel.error) viewModel.textErrore else null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions (onDone = { if (puoRegistrare) logIngresso(viewModel, navController, accessoServizio) })  ,
        )

        if (iscritto != null && GestioneUserLocalStorage.controllaUserRole(Ruolo.RECEPIONIST)) {
            key(iscritto.id) {
                VerificaAccesso(
                    utente = iscritto.id,
                    viewModel = viewModel(factory = abbonamentiViewModelFactory),
                    onServizioSelezionato = { selezionato ->
                        servizioDaVerificare = selezionato
                        accessoServizio = null
                    },
                    onAbbonamentoAttivo = { abbonamentoAttivo = it },
                    onAccessoVerificato = { accessoServizio = it }
                )
            }
        }
        if (uiState.showCertificato){
            VisualizzazioneCertificatoMedico(uiState.certificatoImage, uiState.certificatoScadenza, !uiState.isCertificatoValido)
        }
        if (accessoServizio != null && !certificatoValido) {
            Text("Per registrare l’ingresso serve un certificato medico valido.")
        }
        Button(onClick = {
            logIngresso(viewModel, navController, accessoServizio)
            viewModel.setShowCertificato(false)
        },
            enabled = puoRegistrare) {
            Text("Registra Ingresso")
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