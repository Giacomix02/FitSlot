package it.univaq.grr.fitslot.ui.screens.LoginScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.repository.UserRepositoryImpl
import it.univaq.grr.fitslot.ui.components.CustomTextField
import it.univaq.grr.fitslot.ui.navigator.Screens

private val loginViewModelFactory = viewModelFactory {
    initializer {
        val database = AppDatabase.create()
        val userDao = database.userDao()
        val userRepository = UserRepositoryImpl(userDao)
        LoginViewModel(userRepository = userRepository)
    }
}

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel = viewModel(factory = loginViewModelFactory),
) {


    Column(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.widthIn(max = 440.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Accedi a FitSlot", style = MaterialTheme.typography.headlineMedium)
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomTextField(
                        value = viewModel.emailInput,
                        onValueChange = viewModel::onEmailInputChange,
                        label = "Email",
                        modifier = Modifier.fillMaxWidth(),
                        keyboardActions = KeyboardActions(onDone = { login(viewModel, navController) }),
                    )
                    CustomTextField(
                        value = viewModel.passwordInput,
                        onValueChange = viewModel::onPasswordInputChange,
                        label = "Password",
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardActions = KeyboardActions(onDone = { login(viewModel, navController) }),
                    )
                    if (viewModel.loginError) {
                        Text("Email o password non validi", color = MaterialTheme.colorScheme.error)
                    }
                    Button(
                        onClick = { login(viewModel, navController) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Login") }
                    OutlinedButton(
                        onClick = { navController.navigate(Screens.Registration) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Oppure Registrati") }
                }
            }
        }
    }
}

private fun login(
    viewModel: LoginViewModel,
    navController: NavController
) {
    viewModel.onLoginClick(
        onSuccess = {
            navController.navigate(Screens.Home)
        }
    )
}
