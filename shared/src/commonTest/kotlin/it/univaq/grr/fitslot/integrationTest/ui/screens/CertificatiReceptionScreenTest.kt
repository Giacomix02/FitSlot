package it.univaq.grr.fitslot.integrationTest.ui.screens

import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.repository.CertificatoMedicoRepositoryImpl
import it.univaq.grr.fitslot.data.repository.UserRepositoryImpl
import it.univaq.grr.fitslot.domain.repository.UserRepository
import it.univaq.grr.fitslot.ui.screens.certificatiReception.CertificatiReceptionScreen
import it.univaq.grr.fitslot.ui.screens.certificatiReception.CertificatiReceptionViewModel
import it.univaq.grr.fitslot.unitTest.certificato
import it.univaq.grr.fitslot.unitTest.creaDbInMemoria
import it.univaq.grr.fitslot.unitTest.iscritto
import it.univaq.grr.fitslot.utils.aggiungiGiorni
import it.univaq.grr.fitslot.utils.dataOggi
import kotlinx.coroutines.runBlocking
import kotlin.test.BeforeTest
import kotlin.test.Test

class CertificatiReceptionScreenTest {

    lateinit var database: AppDatabase
    private lateinit var certificatoMedicoRepositoryImpl: CertificatoMedicoRepositoryImpl
    private lateinit var userRepository: UserRepository

    private val oggi = dataOggi()
    private val ieri = aggiungiGiorni(oggi, -1)
    private val traDieciGiorni = aggiungiGiorni(oggi, 10)
    private val traVentiGiorni = aggiungiGiorni(oggi, 20)

    private val anna = "Anna Scaduta"
    private val bruno = "Bruno Vicino"
    private val carla = "Carla Lontana"
    private val tuttiGliIscritti = listOf(anna, bruno, carla)

    @BeforeTest
    fun prepara() = runBlocking<Unit> {
        database = creaDbInMemoria()

        certificatoMedicoRepositoryImpl = CertificatoMedicoRepositoryImpl(database.certificatoMedicoDao(), database.userDao())
        userRepository = UserRepositoryImpl(database.userDao())

        database.userDao().insertUser(iscritto(1, "Anna", "Scaduta", "anna@test.it"))
        database.userDao().insertUser(iscritto(2, "Bruno", "Vicino", "bruno@test.it"))
        database.userDao().insertUser(iscritto(3, "Carla", "Lontana", "carla@test.it"))

        // Anna ha un certificato scaduto, Bruno e Carla due certificati ancora validi
        // ma con scadenze diverse.
        database.certificatoMedicoDao().insert(certificato(1, ieri))
        database.certificatoMedicoDao().insert(certificato(2, traDieciGiorni))
        database.certificatoMedicoDao().insert(certificato(3, traVentiGiorni))
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `tutti gli iscritti rende visibile ogni iscritto esistente`() = runComposeUiTest {
        val viewModel = CertificatiReceptionViewModel(certificatoMedicoRepositoryImpl, userRepository)
        setContent { CertificatiReceptionScreen(vm = viewModel, repositoryCertificati = certificatoMedicoRepositoryImpl, onIndietro = {}) }

        // Attende il caricamento iniziale (init -> cerca(null)) per evitare race sui click.
        attendiUiAction(viewModel, *tuttiGliIscritti.toTypedArray())

        // Filtra la lista, poi torna a mostrare tutti gli iscritti.
        onNodeWithText("Mostra scaduti").performClick()
        attendiUiAction(viewModel, anna)

        onNodeWithText("Tutti gli iscritti").performClick()
        attendiUiAction(viewModel, *tuttiGliIscritti.toTypedArray())

        tuttiGliIscritti.forEach { nome ->
            onNodeWithText(nome).assertIsDisplayed()
        }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `mostra scaduti rende visibili solo i certificati scaduti`() = runComposeUiTest {
        val viewModel = CertificatiReceptionViewModel(certificatoMedicoRepositoryImpl, userRepository)
        setContent { CertificatiReceptionScreen(vm = viewModel, repositoryCertificati = certificatoMedicoRepositoryImpl, onIndietro = {}) }

        // Attende il caricamento iniziale (init -> cerca(null)) per evitare race sui click.
        attendiUiAction(viewModel, *tuttiGliIscritti.toTypedArray())

        onNodeWithText("Mostra scaduti").performClick()
        attendiUiAction(viewModel, anna)

        onNodeWithText(anna).assertIsDisplayed()
        onNodeWithText(bruno).assertDoesNotExist()
        onNodeWithText(carla).assertDoesNotExist()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `cerca in scadenza rende visibili solo i certificati nell'intervallo Dal-Al`() = runComposeUiTest {
        val viewModel = CertificatiReceptionViewModel(certificatoMedicoRepositoryImpl, userRepository)
        setContent { CertificatiReceptionScreen(vm = viewModel, repositoryCertificati = certificatoMedicoRepositoryImpl, onIndietro = {}) }

        // Attende il caricamento iniziale (init -> cerca(null)) per evitare race sui click.
        attendiUiAction(viewModel, *tuttiGliIscritti.toTypedArray())

        // Bruno scade tra 10 giorni: rientra nell'intervallo, Carla (tra 20) e Anna (scaduta) no.
        viewModel.dal = aggiungiGiorni(oggi, 5)
        viewModel.al = aggiungiGiorni(oggi, 15)

        onNodeWithText("Cerca in scadenza").performClick()
        attendiUiAction(viewModel, bruno)

        onNodeWithText(bruno).assertIsDisplayed()
        onNodeWithText(anna).assertDoesNotExist()
        onNodeWithText(carla).assertDoesNotExist()

        // Spostando l'intervallo oltre la scadenza di Bruno, l'unico iscritto visibile diventa Carla.
        viewModel.dal = aggiungiGiorni(oggi, 18)
        viewModel.al = aggiungiGiorni(oggi, 25)
        onNodeWithText("Cerca in scadenza").performClick()
        attendiUiAction(viewModel, carla)

        onNodeWithText(carla).assertIsDisplayed()
        onNodeWithText(anna).assertDoesNotExist()
        onNodeWithText(bruno).assertDoesNotExist()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `cliccando carica certificato viene mostrato il dialogo di caricamento`() = runComposeUiTest {
        val viewModel = CertificatiReceptionViewModel(certificatoMedicoRepositoryImpl, userRepository)
        setContent { CertificatiReceptionScreen(vm = viewModel, repositoryCertificati = certificatoMedicoRepositoryImpl, onIndietro = {}) }

        // Attende il caricamento iniziale (init -> cerca(null)) per evitare race sui click.
        attendiUiAction(viewModel, *tuttiGliIscritti.toTypedArray())

        onAllNodesWithText("Carica certificato").onFirst().performClick()
        waitForIdle()

        onNodeWithText("Seleziona data di scadenza del certificato").assertIsDisplayed()
        onNodeWithText("Carica Certificato").assertIsDisplayed()
        onNodeWithText("Salva").assertIsDisplayed()
        onNodeWithText("Annulla").assertIsDisplayed()
    }

    /**
     * Per evitare race condition: prima che l'assert venga eseguito gli oggetti devono essere caricati.
     *
     * Si basa sul fatto che il viewmodel funzioni come dovrebbe, essendo questa classe un test sulla UI
     */
    @OptIn(ExperimentalTestApi::class)
    private fun ComposeUiTest.attendiUiAction(viewModel: CertificatiReceptionViewModel, vararg attesi: String) {
        try {
            waitUntil(timeoutMillis = 3_000) {
                !viewModel.inCorso && viewModel.elenco.map { "${it.nome} ${it.cognome}" }.toSet() == attesi.toSet()
            }
        } catch (_: ComposeTimeoutException) { assert(false, { "Viewmodel non torna variabili attese" })}
        waitForIdle()
    }
}
