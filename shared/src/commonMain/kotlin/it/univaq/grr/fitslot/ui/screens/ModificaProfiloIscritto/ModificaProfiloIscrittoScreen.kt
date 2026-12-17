package it.univaq.grr.fitslot.ui.screens.ModificaProfiloIscritto

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHostState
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
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CustomTextField(
                value = giorniAvvisoNew,
                label = "Imposta quanti giorni di anticipo vuoi ricevere la mail",
                isRequired = true,
                errorMessage = viewModel.errorMessage,
                onValueChange = {
                    giorniAvvisoNew = it
                },
                placeholder = "Es. 10",
            )

            saveButton(
                enabled = giorniAvvisoNew.isNotBlank(),
                createFunction = { viewModel.saveGiorniAvviso(giorniAvvisoNew, onSuccess = {
                    navController.navigate(Screens.Home)
                }) },
            )
        }

    }
}