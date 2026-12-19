package it.univaq.grr.fitslot.ui.screens.RegistrationScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.repository.UserRepositoryImpl
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.ui.components.CustomTextField
import it.univaq.grr.fitslot.ui.components.DropDownSelector
import it.univaq.grr.fitslot.ui.navigator.Screens
import it.univaq.grr.fitslot.utils.convertMillisToDate

private val registrationViewModelFactory = viewModelFactory {
    initializer {
        val database = AppDatabase.create()
        val userDao = database.userDao()
        val userRepository = UserRepositoryImpl(userDao)
        RegistrationViewModel(userRepository = userRepository)
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    navController: NavController,
    viewModel: RegistrationViewModel = viewModel(factory = registrationViewModelFactory),
) {

    var selectedRuolo by remember { mutableStateOf<Ruolo?>(null) }
    var dataNascita by remember { mutableStateOf<Long?>(null) }
    var mostraCalendario by remember { mutableStateOf(false) }

    BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val colonne = if (maxWidth >= 620.dp) 2 else 1

        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier.widthIn(max = 780.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    if (viewModel.isGestore()) "Registra utente" else "Registrazione",
                    style = MaterialTheme.typography.headlineMedium,
                )
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FlowRow(
                            Modifier.fillMaxWidth(),
                            maxItemsInEachRow = colonne,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            viewModel.fields.forEach { field ->
                                CustomTextField(
                                    value = viewModel.valueOf(field.key),
                                    onValueChange = { viewModel.onValueChange(field.key, it) },
                                    label = field.label,
                                    isRequired = field.required,
                                    errorMessage = viewModel.errorOf(field),
                                    modifier = Modifier.weight(1f),
                                    visualTransformation = if (field.key == "password") {
                                        PasswordVisualTransformation()
                                    } else {
                                        VisualTransformation.None
                                    },
                                    keyboardActions = KeyboardActions(onDone = { register(viewModel, navController) }),
                                )
                            }
                        }
                        Text("Data di nascita")
                        OutlinedButton(onClick = { mostraCalendario = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(dataNascita?.let { convertMillisToDate(it) } ?: "Seleziona data di nascita")
                        }
                        viewModel.dateErrorMessage()?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                        if (viewModel.isGestore()) {
                            DropDownSelector(
                                items = Ruolo.entries,
                                selectedItem = selectedRuolo,
                                onItemSelected = { ruolo ->
                                    selectedRuolo = ruolo
                                    viewModel.onRuoloChanged(ruolo)
                                },
                                label = "Ruolo",
                                itemLabel = { it.value },
                                placeholder = "Seleziona un ruolo",
                                isRequired = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (viewModel.registrationError.value) {
                            Text(viewModel.registrationErrorText.value, color = MaterialTheme.colorScheme.error)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TextButton(onClick = { navController.navigate(Screens.Home) }) { Text("Annulla") }
                            Button(onClick = { register(viewModel, navController) }) { Text("Registrati") }
                        }
                    }
                }
            }
        }
    }

    if (mostraCalendario) {
        val stato = rememberDatePickerState(
            initialSelectedDateMillis = dataNascita,
            initialDisplayedMonthMillis = dataNascita ?: 1009843200000L,
            initialDisplayMode = DisplayMode.Input,
        )
        DatePickerDialog(
            onDismissRequest = { mostraCalendario = false },
            confirmButton = {
                TextButton(
                    enabled = stato.selectedDateMillis != null,
                    onClick = {
                        dataNascita = stato.selectedDateMillis
                        viewModel.onDateChange(dataNascita)
                        mostraCalendario = false
                    },
                ) { Text("Conferma") }
            },
            dismissButton = { TextButton(onClick = { mostraCalendario = false }) { Text("Annulla") } },
        ) { DatePicker(state = stato) }
    }
}

private fun register(
    viewModel: RegistrationViewModel,
    navController: NavController
) {
    viewModel.onRegisterClick(
        onSuccess = {
            navController.navigate(Screens.Home)
        }
    )
}
