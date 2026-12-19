package it.univaq.grr.fitslot.unitTest.ui.navigator

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import it.univaq.grr.fitslot.ui.navigator.Navigation
import it.univaq.grr.fitslot.ui.navigator.Screens
import it.univaq.grr.fitslot.data.local.LocalStorage
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.utils.GestioneUserLocalStorage
import kotlin.test.Test
import kotlin.test.assertTrue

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

            onNodeWithContentDescription("Apri il menù").assertDoesNotExist()
            runOnUiThread { onNodeWithContentDescription("Corsi").performClick() }
            waitForIdle()

            onNodeWithContentDescription("Aggiungi corso").assertIsDisplayed()
            onNodeWithContentDescription("Aggiungi fascia oraria").assertDoesNotExist()

            // Riduci la finestra e cambia schermata dal menù mobile.
            runOnUiThread { width.value = 390.dp }
            onNodeWithContentDescription("Aggiungi corso").assertIsDisplayed()
            onNodeWithContentDescription("Apri il menù").performClick()
            onNodeWithContentDescription("Chiudi il menù").assertIsDisplayed()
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
            val width = mutableStateOf(900.dp)
            setContent {
                navController = rememberNavController()
                Box(Modifier.width(width.value)) { Navigation(navController = navController) }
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
            onNodeWithText("Accesso riservato").assertIsDisplayed()

            // Registration
            navigateTo(Screens.Registration)
            onNodeWithText("Registrati").performScrollTo().assertIsDisplayed()

            // Certificato medico (non iscritto -> messaggio di accesso)
            navigateTo(Screens.CertificatoMedico)
            onNodeWithText("Accesso riservato").assertIsDisplayed()

            // Certificati reception (non receptionist -> messaggio di accesso)
            navigateTo(Screens.CertificatiReception)
            onNodeWithText("Accesso riservato").assertIsDisplayed()

            // Corsi
            navigateTo(Screens.CorsiScreen)
            onNodeWithContentDescription("Aggiungi corso").assertIsDisplayed()

            // Fasce orarie
            navigateTo(Screens.FasceOrarieScreen)
            onNodeWithContentDescription("Aggiungi fascia oraria").assertIsDisplayed()

            // Log accesso
            navigateTo(Screens.LogAccesso)
            onNodeWithText("Accesso riservato").assertIsDisplayed()

            // Upload certificato medico (senza utente selezionato)
            navigateTo(Screens.UploadCertificatoMedicoScreen)
            onNodeWithText("Accesso riservato").assertIsDisplayed()

            // Creazione sala (gestore)
            navigateTo(Screens.CreazioneSala)
            onNodeWithText("Gestione sale").performScrollTo().assertIsDisplayed()

            // Abbonamenti (gestore)
            navigateTo(Screens.Abbonamenti)
            onNode(hasText("Abbonamenti") and !hasContentDescription("Abbonamenti")).performScrollTo().assertIsDisplayed()

            // Piani a punti (gestore)
            navigateTo(Screens.PianiAPunti)
            onNode(hasText("Piani a punti") and !hasContentDescription("Piani a punti")).performScrollTo().assertIsDisplayed()

            val gestore = GestioneUserLocalStorage.getCurrentUser()!!
            runOnUiThread { GestioneUserLocalStorage.updateUserLocalStorage(gestore.copy(ruolo = Ruolo.RECEPIONIST)) }
            navigateTo(Screens.CertificatiReception)
            onNodeWithText("Iscritti e certificati medici").assertIsDisplayed()
            navigateTo(Screens.LogAccesso)
            onNodeWithText("Matricola *").assertIsDisplayed()
            onNodeWithText("Registra ingresso").assertIsNotEnabled()
            onNode(hasSetTextAction()).performTextInput("1002")
            val iscrittoDemo = "1002 – Iscritto Iscritto"
            waitUntilAtLeastOneExists(hasText(iscrittoDemo), timeoutMillis = 5_000)
            onNodeWithText(iscrittoDemo).performClick()
            waitUntilAtLeastOneExists(hasText("Ingresso non disponibile"), timeoutMillis = 5_000)
            onNodeWithText("Nessun abbonamento assegnato").assertIsDisplayed()
            onNodeWithText("Non presente").assertIsDisplayed()
            onNodeWithText("Registra ingresso").assertIsNotEnabled()

            val abbonamento = onNodeWithText("Abbonamento")
            val certificato = onNodeWithText("Certificato medico")
            assertTrue(certificato.getUnclippedBoundsInRoot().left > abbonamento.getUnclippedBoundsInRoot().left)
            runOnUiThread { width.value = 390.dp }
            assertTrue(certificato.getUnclippedBoundsInRoot().top > abbonamento.getUnclippedBoundsInRoot().top)
            onNodeWithText("Registra ingresso").assertIsNotEnabled()
            runOnUiThread { width.value = 900.dp }
            navigateTo(Screens.UploadCertificatoMedicoScreen)
            onNodeWithText("Seleziona un iscritto dalla gestione certificati.").assertIsDisplayed()

            runOnUiThread { GestioneUserLocalStorage.updateUserLocalStorage(gestore.copy(ruolo = Ruolo.ISCRITTO)) }
            navigateTo(Screens.CertificatoMedico)
            val certificatoAssente = "Il tuo certificato medico non è presente nel sistema."
            waitUntilAtLeastOneExists(hasText(certificatoAssente), timeoutMillis = 5_000)
            onNodeWithText(certificatoAssente).assertIsDisplayed()
            navigateTo(Screens.ModificaProfiloIscritto)
            onNodeWithText("Imposta quanti giorni di anticipo vuoi ricevere la mail", substring = true).assertIsDisplayed()

            runOnUiThread { onNodeWithContentDescription("Esci").performClick() }
            onNodeWithText("Benvenuto in FitSlot").assertIsDisplayed()
        } finally {
            LocalStorage.deleteAll()
        }
    }
}
