package it.univaq.grr.fitslot

import it.univaq.grr.fitslot.data.exceptions.CertificatoMedicoNonTrovatoException
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.local.entity.CertificatoMedicoEntity
import it.univaq.grr.fitslot.data.local.entity.UserEntity
import it.univaq.grr.fitslot.data.repository.CertificatoMedicoRepositoryImpl
import it.univaq.grr.fitslot.data.repository.UserRepositoryImpl
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.unitTest.creaDbInMemoria
import it.univaq.grr.fitslot.utils.convertMillisToDate
import it.univaq.grr.fitslot.data.repository.LogAccessoRepositoryImpl
import it.univaq.grr.fitslot.data.repository.UserRepositoryImpl
import it.univaq.grr.fitslot.ui.screens.LogIngresso.LogAccessoViewModel
import it.univaq.grr.fitslot.utils.MediaStorage
import it.univaq.grr.fitslot.utils.aggiungiGiorni
import it.univaq.grr.fitslot.utils.dataOggi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.*

class CertificatiReceptionTest {
    private lateinit var db: AppDatabase
    private lateinit var certificatoMedicoRepositoryImpl: CertificatoMedicoRepositoryImpl
    private lateinit var userRepository: UserRepositoryImpl
    private val oggi = "2026-11-20"

    @BeforeTest
    fun prepara() = runBlocking<Unit> {
        impostaUtenteGestioneTest(Ruolo.RECEPIONIST)
        db = creaDbInMemoria()
        certificatoMedicoRepositoryImpl = CertificatoMedicoRepositoryImpl(db.certificatoMedicoDao(), db.userDao())
        userRepository = UserRepositoryImpl(db.userDao())
        db.userDao().insertUser(UserEntity(1, "uno@test.it", "", "", "uno", "Anna", "Rossi", "", "", "", "", 10,"",Ruolo.ISCRITTO))
        db.userDao().insertUser(UserEntity(2, "due@test.it", "", "", "due", "Luca", "Verdi", "", "", "", "", 10, "",Ruolo.ISCRITTO))
        db.userDao().insertUser(UserEntity(3, "tre@test.it", "", "", "tre", "Sara", "Bianchi", "", "", "", "", 10, "",Ruolo.ISCRITTO))
        db.certificatoMedicoDao().insert(CertificatoMedicoEntity(path = "foto", scadenza = "2026-11-19", userId = 1))
        db.certificatoMedicoDao().insert(CertificatoMedicoEntity(path = "foto", scadenza = "1795132800000", userId = 2))
    }

    @AfterTest
    fun chiudi() {
        db.close()
        impostaUtenteGestioneTest(null)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun ingressoRiconosceIlCertificatoValidoDellIscrittoAncheSenzaAnteprima() = runBlocking {
        db.certificatoMedicoDao().insert(CertificatoMedicoEntity(
            path = "certificato-di-test-assente.png",
            scadenza = aggiungiGiorni(dataOggi(), 30),
            userId = 3
        ))
        Dispatchers.setMain(UnconfinedTestDispatcher())
        try {
            val vm = LogAccessoViewModel(
                MediaStorage(), LogAccessoRepositoryImpl(db.logAccessoDao()), UserRepositoryImpl(db.userDao()), repository
            )
            val iscritti = repository.iscritti()
            vm.onUserSelected(iscritti.first { it.id == 3L })
            vm.bringUpCertificato().join()

            assertEquals(3L, vm.uiState.value.certificatoUtenteId)
            assertTrue(vm.uiState.value.isCertificatoValido)
            assertNull(vm.uiState.value.certificatoImage)

            vm.onUserSelected(iscritti.first { it.id == 1L })
            assertFalse(vm.uiState.value.isCertificatoValido)
            assertNull(vm.uiState.value.certificatoUtenteId)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun mostraSoloScaduti() = runBlocking<Unit> {
        val elenco = certificatoMedicoRepositoryImpl.certificati(true, oggi, oggi, oggi)
        assertEquals(listOf("Anna"), elenco.map { it.utente.nome })
        assertEquals("19/11/2026", convertMillisToDate(elenco[0].scadenza) )
    }

    @Test
    fun mostraNonScadutiNellIntervallo() = runBlocking<Unit> {
        assertEquals(listOf("Luca"), certificatoMedicoRepositoryImpl.certificati(false, oggi, oggi, oggi).map { it.utente.nome })
        assertTrue(certificatoMedicoRepositoryImpl.certificati(false, "2026-11-21", "2026-11-22", oggi).isEmpty())
    }

    @Test
    fun certificatoRealeDelSoloIscrittoScelto() = runBlocking<Unit> {
        val certificati = CertificatoMedicoRepositoryImpl(db.certificatoMedicoDao(), db.userDao())
        val anna = userRepository.getAllIscritti().first { it.id == 1L }
        val sara = userRepository.getAllIscritti().first { it.id == 3L }


        assertEquals("19/11/2026", convertMillisToDate( certificati.getCertificatoMedicoByUser(anna).scadenza))
        assertFailsWith<CertificatoMedicoNonTrovatoException> { certificati.getCertificatoMedicoByUser(sara) }
        db.certificatoMedicoDao().insert(CertificatoMedicoEntity(path = "rinnovo", scadenza = "2027-01-01", userId = 1))
        assertEquals("rinnovo", certificati.getCertificatoMedicoByUser(anna).path)

    }

    @Test
    fun prendeLaScadenzaMaggioreNonLIdMaggiore() = runBlocking<Unit> {
        db.certificatoMedicoDao().insert(CertificatoMedicoEntity(path = "più recente", scadenza = "1798761600000", userId = 1))
        db.certificatoMedicoDao().insert(CertificatoMedicoEntity(path = "vecchio", scadenza = "01-11-2026", userId = 1))
        assertEquals("più recente", db.certificatoMedicoDao().getByUserId(1)?.path)
    }
}
