package it.univaq.grr.fitslot.unitTest.ui.navigator

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import it.univaq.grr.fitslot.Navigation
import it.univaq.grr.fitslot.Screens
import it.univaq.grr.fitslot.data.local.LocalStorage
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.domain.models.User
import kotlin.test.Test

class NavHostTest {

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `il fab cambia quando si naviga tra le schermate`() = runComposeUiTest {
        LocalStorage.deleteAll()
        LocalStorage.addLocalStorage(
            "user",
            User(
                id = 1,
                email = "gestore@test.it",
                password = "password",
                username = "gestore",
                nome = "Mario",
                cognome = "Rossi",
                dataNascita = "1/1/1970",
                telefono = "000000000",
                indirizzo = "Via Test 1",
                citta = "L'Aquila",
                giorniAvvisoScadenzaCertificato = 10,
                emailContatto = "gestore@test.it",
                ruolo = Ruolo.GESTORE,
            ),
        )

        try {
            val width = mutableStateOf(900.dp)
            setContent {
                Box(Modifier.width(width.value)) { Navigation() }
            }

            // La Home non registra alcun FAB.
            onNodeWithContentDescription("Aggiungi corso").assertDoesNotExist()
            onNodeWithContentDescription("Aggiungi fascia oraria").assertDoesNotExist()

            // Il menu è già visibile nella finestra larga.
            onNodeWithContentDescription("Apri il menù").assertDoesNotExist()
            runOnUiThread { onNodeWithContentDescription("Corsi").performClick() }
            waitForIdle()

            onNodeWithContentDescription("Aggiungi corso").assertIsDisplayed()
            onNodeWithContentDescription("Aggiungi fascia oraria").assertDoesNotExist()

            // Nella finestra stretta si apre il menu prima di cambiare pagina.
            runOnUiThread { width.value = 390.dp }
            onNodeWithContentDescription("Aggiungi corso").assertIsDisplayed()
            onNodeWithContentDescription("Apri il menù").performClick()
            onNodeWithContentDescription("Chiudi il menù").assertIsDisplayed()

            runOnUiThread { width.value = 900.dp }
            onNodeWithContentDescription("Chiudi il menù").assertDoesNotExist()
            runOnUiThread { width.value = 390.dp }
            onNodeWithContentDescription("Chiudi il menù").assertIsNotDisplayed()

            onNodeWithContentDescription("Apri il menù").performClick()
            runOnUiThread { onNodeWithContentDescription("Fasce orarie").performClick() }
            waitForIdle()

            onNodeWithContentDescription("Aggiungi fascia oraria").assertIsDisplayed()
            onNodeWithContentDescription("Aggiungi corso").assertDoesNotExist()
        } finally {
            LocalStorage.deleteAll()
        }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `ogni schermata e navigabile e mostra contenuto`() = runComposeUiTest {
        LocalStorage.deleteAll()
        LocalStorage.addLocalStorage(
            "user",
            User(
                id = 1,
                email = "gestore@test.it",
                password = "password",
                username = "gestore",
                nome = "Mario",
                cognome = "Rossi",
                dataNascita = "1/1/1970",
                telefono = "000000000",
                indirizzo = "Via Test 1",
                citta = "L'Aquila",
                giorniAvvisoScadenzaCertificato = 10,
                emailContatto = "gestore@test.it",
                ruolo = Ruolo.GESTORE,
            ),
        )

        try {
            lateinit var navController: NavHostController
            setContent {
                navController = rememberNavController()
                Navigation(navController = navController)
            }

            fun navigateTo(screen: Screens) {
                runOnUiThread { navController.navigate(screen) { launchSingleTop = true } }
                waitForIdle()
            }

            // Home (utente loggato)
            navigateTo(Screens.Home)
            onNodeWithText("Home gestore").assertIsDisplayed()

            // Login
            navigateTo(Screens.Login)
            onNodeWithText("Login").assertIsDisplayed()

            // Registration
            navigateTo(Screens.Registration)
            onNodeWithText("Registrati").performScrollTo().assertIsDisplayed()

            // Certificato medico (non iscritto -> messaggio di accesso)
            navigateTo(Screens.CertificatoMedico)
            onNodeWithText("Il mio certificato medico").performScrollTo().assertIsDisplayed()

            // Certificati reception (non receptionist -> messaggio di accesso)
            navigateTo(Screens.CertificatiReception)
            onNodeWithText("Accesso riservato alla reception.").assertIsDisplayed()

            // Corsi
            navigateTo(Screens.CorsiScreen)
            onNodeWithContentDescription("Aggiungi corso").assertIsDisplayed()

            // Fasce orarie
            navigateTo(Screens.FasceOrarieScreen)
            onNodeWithContentDescription("Aggiungi fascia oraria").assertIsDisplayed()

            // Log accesso
            navigateTo(Screens.LogAccesso)
            onNodeWithText("Le matricole iniziano da 1000").assertIsDisplayed()

            // Upload certificato medico (senza utente selezionato)
            navigateTo(Screens.UploadCertificatoMedicoScreen)
            onNodeWithText("Seleziona un iscritto dalla gestione certificati.").assertIsDisplayed()

            // Creazione sala (gestore)
            navigateTo(Screens.CreazioneSala)
            onNodeWithText("Gestione sale").performScrollTo().assertIsDisplayed()

            // Abbonamenti (gestore)
            navigateTo(Screens.Abbonamenti)
            onNode(hasText("Abbonamenti") and !hasContentDescription("Abbonamenti")).performScrollTo().assertIsDisplayed()

            // Piani a punti (gestore)
            navigateTo(Screens.PianiAPunti)
            onNode(hasText("Piani a punti") and !hasContentDescription("Piani a punti")).performScrollTo().assertIsDisplayed()

            /*
            TODO: quando la nuova navbar è merged, importare la lista di
            TODO: "tutti i nomi da visualizzare per ogni schermata"
            TODO: e usarla per automatizzare questo test
            */
        } finally {
            LocalStorage.deleteAll()
        }
    }
}
