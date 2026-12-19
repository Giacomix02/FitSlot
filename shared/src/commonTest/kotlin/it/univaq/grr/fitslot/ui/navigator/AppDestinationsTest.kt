package it.univaq.grr.fitslot.ui.navigator

import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.domain.models.User
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppDestinationsTest {

    private fun utente(ruolo: Ruolo) = User(
        email = "test@fitslot.it",
        password = "password",
        username = "utente",
        nome = "Mario",
        cognome = "Rossi",
        dataNascita = "2000-01-01",
        telefono = "3330000000",
        indirizzo = "Via Roma 1",
        citta = "L'Aquila",
        giorniAvvisoScadenzaCertificato = 10,
        emailContatto = "contatto@fitslot.it",
        ruolo = ruolo,
    )

    private fun schermate(
        user: User?,
        surface: NavSurface,
        testing: Boolean = false,
    ) = AppDestinations.visibleFor(user, surface, testing).map { it.screen }.toSet()

    @Test
    fun `ospite vede solo login e registrazione in home`() {
        assertEquals(
            setOf(Screens.Login, Screens.Registration),
            schermate(null, NavSurface.HOME),
        )
    }

    @Test
    fun `ospite vede home login e registrazione nel menù laterale`() {
        assertEquals(
            setOf(Screens.Home, Screens.Login, Screens.Registration),
            schermate(null, NavSurface.DRAWER),
        )
    }

    @Test
    fun `gestore vede le pagine di gestione ma non quelle della reception`() {
        val visibili = schermate(utente(Ruolo.GESTORE), NavSurface.DRAWER)

        assertTrue(Screens.CreazioneSala in visibili)
        assertTrue(Screens.Abbonamenti in visibili)
        assertTrue(Screens.PianiAPunti in visibili)
        assertTrue(Screens.FasceOrarieScreen in visibili)
        assertTrue(Screens.CorsiScreen in visibili)
        assertTrue(Screens.Registration in visibili)

        assertFalse(Screens.CertificatiReception in visibili)
        assertFalse(Screens.LogAccesso in visibili)
        assertFalse(Screens.Login in visibili)
    }

    @Test
    fun `iscritto vede il certificato medico e il profilo`() {
        assertEquals(
            setOf(Screens.Home, Screens.CertificatoMedico, Screens.ModificaProfiloIscritto),
            schermate(utente(Ruolo.ISCRITTO), NavSurface.DRAWER),
        )
    }

    @Test
    fun `receptionist vede solo le pagine di reception`() {
        assertEquals(
            setOf(Screens.Home, Screens.CertificatiReception, Screens.LogAccesso),
            schermate(utente(Ruolo.RECEPIONIST), NavSurface.DRAWER),
        )
    }

    @Test
    fun `il bypass testing mostra tutte le pagine`() {
        val home = schermate(null, NavSurface.HOME, testing = true)
        val drawer = schermate(null, NavSurface.DRAWER, testing = true)

        assertTrue(Screens.CertificatoMedico in home)
        assertTrue(Screens.CreazioneSala in home)
        assertTrue(Screens.CertificatiReception in drawer)
        assertTrue(Screens.Home in drawer)
    }

    @Test
    fun `allenatore vede solo home nel menù laterale`() {
        assertEquals(setOf(Screens.Home), schermate(utente(Ruolo.ALLENATORE), NavSurface.DRAWER))
    }

    @Test
    fun `il menù laterale contiene la home ma non le pagine nascoste`() {
        val menu = schermate(utente(Ruolo.GESTORE), NavSurface.DRAWER)

        assertTrue(Screens.Home in menu)
        assertFalse(Screens.UploadCertificatoMedicoScreen in menu)
    }

    @Test
    fun `le policy di accesso rispettano ruoli e ospiti`() {
        assertTrue(AccessPolicy.Public.allows(null))
        assertTrue(AccessPolicy.Authenticated.allows(utente(Ruolo.ISCRITTO)))
        assertFalse(AccessPolicy.Authenticated.allows(null))

        val gestore = AccessPolicy.roles(Ruolo.GESTORE)
        assertTrue(gestore.allows(utente(Ruolo.GESTORE)))
        assertFalse(gestore.allows(utente(Ruolo.ISCRITTO)))
        assertFalse(gestore.allows(null))

        val registrazione = AccessPolicy.guestsOr(Ruolo.GESTORE)
        assertTrue(registrazione.allows(null))
        assertTrue(registrazione.allows(utente(Ruolo.GESTORE)))
        assertFalse(registrazione.allows(utente(Ruolo.RECEPIONIST)))

        assertTrue(gestore.allows(null, testing = true))
    }
}
