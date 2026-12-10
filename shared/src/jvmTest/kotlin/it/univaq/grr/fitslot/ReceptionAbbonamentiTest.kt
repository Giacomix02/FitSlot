package it.univaq.grr.fitslot

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import it.univaq.grr.fitslot.data.local.entity.*
import it.univaq.grr.fitslot.data.repository.ReceptionRepository
import it.univaq.grr.fitslot.domain.models.AccessoServizio
import it.univaq.grr.fitslot.domain.models.CostoServizio
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.ui.screens.LogIngresso.AbbonamentiIscrittoViewModel
import it.univaq.grr.fitslot.ui.screens.LogIngresso.VerificaAccesso
import it.univaq.grr.fitslot.ui.screens.certificatiReception.AbbonamentiIscrittoDialog
import it.univaq.grr.fitslot.unitTest.creaDbInMemoria
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalTestApi::class)
class ReceptionAbbonamentiTest {
    @Test
    fun senzaAbbonamentoLaVerificaNonAbilitaLIngresso() {
        val db = creaDbInMemoria()
        try {
            val viewModel = AbbonamentiIscrittoViewModel(ReceptionRepository(db))
            var abbonamentoAttivo: Boolean? = null
            runComposeUiTest {
                setContent {
                    MaterialTheme {
                        VerificaAccesso(1, viewModel, {}, { abbonamentoAttivo = it }, {})
                    }
                }
                waitUntil(timeoutMillis = 5_000) {
                    onAllNodesWithText("Nessun abbonamento assegnato").fetchSemanticsNodes().isNotEmpty()
                }
                assertEquals(false, abbonamentoAttivo)
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun assegnaControllaERegistraRateDallaSchermata() {
        val db = creaDbInMemoria()
        try {
            val dao = ReceptionRepository(db)
            runBlocking {
                inserisciIscritto(db)
                db.catalogoDao().inserisciPianoAPunti(PianoAPuntiEntity(1, "Dieci ingressi", "dieci ingressi", 7000, 10))
                db.salaDao().inserisci(SalaEntity(1, "Pesi", 10))
            }
            val viewModel = AbbonamentiIscrittoViewModel(dao)
            var accessoVerificato: AccessoServizio? = null
            val mostraPagamenti = mutableStateOf(true)
            runComposeUiTest {
                setContent {
                    MaterialTheme {
                        if (mostraPagamenti.value) {
                            AbbonamentiIscrittoDialog(1, { mostraPagamenti.value = false }, viewModel)
                        } else {
                            VerificaAccesso(1, viewModel, {}) { accessoVerificato = it }
                        }
                    }
                }

                fun attendi(testo: String) {
                    waitUntil(timeoutMillis = 5_000) { onAllNodesWithText(testo).fetchSemanticsNodes().isNotEmpty() }
                }

                attendi("Nessun abbonamento assegnato")
                onNodeWithText("Assegna piano").performClick()
                onNodeWithText("Piano a catalogo").performClick()
                onNodeWithText("Dieci ingressi").performClick()
                onNodeWithText("Servizio da includere").performClick()
                onNodeWithText("Sala: Pesi").performClick()
                onNodeWithText("Costo in ingressi").performTextInput("6")
                onNodeWithText("Includi servizio").performScrollTo().performClick()
                onNodeWithText("Conferma assegnazione").performScrollTo().performClick()
                attendi("Piano assegnato")
                onNodeWithText("Verifica accesso").assertDoesNotExist()

                onNodeWithText("Importo in euro").performScrollTo().performTextInput("30")
                onNodeWithText("Registra pagamento").performScrollTo().performClick()
                attendi("Pagato: 30,00 € · Da pagare: 40,00 €")

                onNodeWithText("Importo in euro").performScrollTo().performTextInput("41")
                onNodeWithText("Registra pagamento").performScrollTo().performClick()
                attendi("Inserisci un importo positivo che non superi il residuo")
                onNodeWithText("Pagato: 30,00 € · Da pagare: 40,00 €").assertExists()

                onNodeWithText("41").performTextReplacement("40")
                onNodeWithText("Registra pagamento").performScrollTo().performClick()
                attendi("Pagato: 70,00 € · Da pagare: 0,00 €")
                onNodeWithText("Chiudi").performClick()
                attendi("Ingressi residui: 10")
                onNodeWithText("Sala: Pesi · 6 ingressi").assertExists()
                onNodeWithText("Registra pagamento").assertDoesNotExist()
                onNodeWithText("Servizio", substring = false).performClick()
                onNodeWithText("Sala: Pesi", substring = false).performClick()
                onNodeWithText("Saldo sufficiente").assertExists()
                onNodeWithText("Verifica accesso").performClick()
                attendi("Accesso consentito")
                val accesso = checkNotNull(accessoVerificato)
                runBlocking {
                    val ora = System.currentTimeMillis()
                    dao.registraAccesso(1, accesso.iscrizione, accesso.servizio, ora)
                    assertEquals(4, dao.iscrizioni(1).single().residui)
                    assertContains(dao.verificaAccesso(1, accesso.iscrizione, accesso.servizio, ora), "ingressi insufficienti")
                }
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun accessoNegatoSeIlSaldoNonBastaEPagamentiInvalidiRifiutati() = runBlocking {
        val db = creaDbInMemoria()
        try {
            inserisciIscritto(db)
            db.catalogoDao().inserisciPianoAPunti(PianoAPuntiEntity(1, "Ingresso", "ingresso", 7000, 1))
            db.salaDao().inserisci(SalaEntity(1, "Pesi", 10))
            val dao = ReceptionRepository(db)
            val ora = System.currentTimeMillis()
            val sala = dao.servizi().single()
            dao.assegna(1, dao.piani().single(), listOf(CostoServizio(sala, 2)), ora)
            val iscrizione = dao.iscrizioni(1).single()

            assertContains(dao.verificaAccesso(1, iscrizione, sala, ora), "ingressi insufficienti")
            assertFailsWith<IllegalArgumentException> { dao.registraPagamento(1, iscrizione, 0, ora) }
            assertFailsWith<IllegalArgumentException> { dao.registraPagamento(1, iscrizione, -1, ora) }
            assertEquals(0L, dao.totalePagato(1, iscrizione.id, true))
        } finally {
            db.close()
        }
    }

    @Test
    fun verificaCorsoInFasciaEAbbonamentoScaduto() = runBlocking {
        val db = creaDbInMemoria()
        try {
            inserisciIscritto(db)
            val dao = ReceptionRepository(db)
            db.catalogoDao().inserisciAbbonamento(AbbonamentoEntity(1, "Mensile", "mensile", 7000, 30))
            val adesso = java.time.LocalDateTime.of(2026, 12, 7, 12, 0)
            val ora = adesso.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
            db.fasciaOrariaDao().insertAll(FasciaOrariaEntity(1, "2026-12-07T11:00", "2026-12-07T13:00"))
            db.corsoDao().insertAll(CorsoEntity(1, "Pilates", 1, 1))
            db.catalogoDao().associaCorsi(listOf(CorsoAbbonamentoEntity(1, 1)))
            dao.assegna(1, dao.piani().single(), emptyList(), ora)
            val iscrizione = dao.iscrizioni(1).single()
            val corso = dao.servizi().single()

            assertEquals("Accesso consentito", dao.verificaAccesso(1, iscrizione, corso, ora))
            assertContains(dao.verificaAccesso(1, iscrizione, corso, ora + 7_200_000), "fuori dalla fascia")
            assertContains(dao.verificaAccesso(1, iscrizione, corso, ora + 31 * 86_400_000L), "fuori validità")
        } finally {
            db.close()
        }
    }

    @Test
    fun gliIngressiPrenotatiNonSonoDisponibili() = runBlocking {
        val db = creaDbInMemoria()
        try {
            inserisciIscritto(db)
            db.catalogoDao().inserisciPianoAPunti(PianoAPuntiEntity(1, "Ingressi", "ingressi", 7000, 10))
            val dao = ReceptionRepository(db)
            db.iscrizioneDao().inserisciPiano(IscrizionePianoAPuntiEntity(1, 1, ingressiResidui = 10, ingressiPrenotati = 2))

            assertEquals(8, dao.iscrizioni(1).single().residui)
            assertEquals(0, db.iscrizioneDao().scalaIngressi(1, 1, 9))
            assertEquals(1, db.iscrizioneDao().scalaIngressi(1, 1, 8))
            assertEquals(0, dao.iscrizioni(1).single().residui)
        } finally {
            db.close()
        }
    }

    private suspend fun inserisciIscritto(db: it.univaq.grr.fitslot.data.local.AppDatabase) {
        db.userDao().insertUser(UserEntity(
            id = 1, email = "test", password = "", salt = "", username = "test",
            nome = "Mario", cognome = "", dataNascita = "", telefono = "", indirizzo = "",
            citta = "", emailContatto = "", ruolo = Ruolo.ISCRITTO
        ))
    }
}
