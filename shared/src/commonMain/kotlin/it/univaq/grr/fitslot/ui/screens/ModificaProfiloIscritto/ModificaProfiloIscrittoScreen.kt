package it.univaq.grr.fitslot.ui.screens.ModificaProfiloIscritto

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import it.univaq.grr.fitslot.ui.navigator.Screens
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.repository.UserRepositoryImpl
import it.univaq.grr.fitslot.ui.components.CustomTextField
import it.univaq.grr.fitslot.ui.components.saveButton


private val modificaProfiloViewModelFactory = viewModelFactory {
    initializer {
        val database = AppDatabase.create()
        val userDao = database.userDao()
        val userRepository = UserRepositoryImpl(userDao)
        ModificaProfiloIscrittoViewModel(userRepository = userRepository)
    }
}

@Composable
fun ModificaProfiloIscrittoScreen(
    navController: NavController,
    viewModel: ModificaProfiloIscrittoViewModel = viewModel(factory = modificaProfiloViewModelFactory),
) {


    val giorniDiAvvisoDB by viewModel.giorniDiAvviso.collectAsStateWithLifecycle()

    var giorniAvvisoNew by remember { mutableStateOf("") }

    // Precompila il campo con il valore salvato appena arriva dal DB,
    // senza sovrascrivere quello che l'utente sta scrivendo.
    LaunchedEffect(giorniDiAvvisoDB) {
        val valoreDb = giorniDiAvvisoDB
        if (valoreDb != null && giorniAvvisoNew.isBlank()) {
            giorniAvvisoNew = valoreDb.toString()
        }
    }


    Column(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.widthIn(max = 620.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Gestisci il tuo account", style = MaterialTheme.typography.headlineMedium)
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Promemoria certificato", style = MaterialTheme.typography.titleLarge)
                    CustomTextField(
                        value = giorniAvvisoNew,
                        label = "Imposta quanti giorni di anticipo vuoi ricevere la mail",
                        isRequired = true,
                        errorMessage = viewModel.errorMessage,
                        onValueChange = { giorniAvvisoNew = it },
                        placeholder = "Es. 10",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    saveButton(text = "Salva", enabled = giorniAvvisoNew.isNotBlank()) {
                        viewModel.saveGiorniAvviso(giorniAvvisoNew, onSuccess = {
                            navController.navigate(Screens.Home)
                        })
                    }
                }
            }
        }
    }
}
