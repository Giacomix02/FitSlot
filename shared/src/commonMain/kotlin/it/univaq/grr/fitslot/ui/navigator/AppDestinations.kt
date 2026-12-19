package it.univaq.grr.fitslot.ui.navigator

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Loyalty
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Upload
import androidx.compose.ui.graphics.vector.ImageVector
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.domain.models.User

/**
 * Regole di accesso a una destinazione.
 *
 * - [roles]: ruoli autenticati ammessi.
 * - [guests]: se `true`, anche un utente non autenticato può accedere.
 *
 * Il flag [testing] è il bypass usato dall'ambiente di test (`TESTING=true`).
 */
data class AccessPolicy(
    val roles: Set<Ruolo> = emptySet(),
    val guests: Boolean = false,
) {
    fun allows(user: User?, testing: Boolean = false): Boolean {
        if (testing) return true
        return if (user == null) guests else user.ruolo in roles
    }

    companion object {
        /** Tutti, autenticati e non. */
        val Public = AccessPolicy(roles = Ruolo.entries.toSet(), guests = true)

        /** Qualsiasi utente autenticato. */
        val Authenticated = AccessPolicy(roles = Ruolo.entries.toSet())

        /** Solo i ruoli indicati, utente autenticato. */
        fun roles(vararg ruoli: Ruolo) = AccessPolicy(roles = ruoli.toSet())

        /** Ospiti oppure i ruoli indicati. */
        fun guestsOr(vararg ruoli: Ruolo) = AccessPolicy(roles = ruoli.toSet(), guests = true)
    }
}

/** Superfici dell'app in cui una destinazione può comparire. */
enum class NavSurface {
    DRAWER,
    HOME,
}

/**
 * Descrizione dichiarativa di una pagina: etichetta, icona, permessi e
 * superfici in cui mostrarla.
 */
data class AppDestination(
    val screen: Screens,
    val label: String,
    val icon: ImageVector,
    val access: AccessPolicy,
    val surfaces: Set<NavSurface> = setOf(
        NavSurface.DRAWER,
        NavSurface.HOME,
    ),
    val description: String = "",
    val group: String? = null,
    val action: String? = null,
)

/**
 * Punto unico in cui dichiarare pagine e permessi.
 *
 * Per aggiungere una pagina:
 * 1. aggiungi la destinazione in [Screens];
 * 2. aggiungi la voce qui con [AccessPolicy] e [NavSurface] desiderati;
 * 3. registra la rotta in `Navigation` (la guardia usa questo registro).
 *
 * Menù laterale, home e protezione delle rotte leggono tutti
 * da [all], quindi non ci sono permessi duplicati in giro per l'app.
 */
object AppDestinations {

    val Home = AppDestination(
        screen = Screens.Home,
        label = "Home",
        icon = Icons.Filled.Home,
        access = AccessPolicy.Public,
        surfaces = setOf(NavSurface.DRAWER),
        description = "Panoramica",
    )

    val CertificatoMedico = AppDestination(
        screen = Screens.CertificatoMedico,
        label = "Il mio certificato medico",
        icon = Icons.Filled.MedicalServices,
        access = AccessPolicy.roles(Ruolo.ISCRITTO),
        description = "Consulta il tuo certificato medico.",
        action = "Apri certificato",
    )

    val ModificaProfilo = AppDestination(
        screen = Screens.ModificaProfiloIscritto,
        label = "Gestisci il tuo account",
        icon = Icons.Filled.Edit,
        access = AccessPolicy.roles(Ruolo.ISCRITTO),
        description = "Imposta il promemoria per la scadenza del certificato.",
        action = "Apri impostazioni",
    )

    val CreazioneSala = AppDestination(
        screen = Screens.CreazioneSala,
        label = "Sale",
        group = "Spazi e attività",
        icon = Icons.Filled.Domain,
        access = AccessPolicy.roles(Ruolo.GESTORE),
        description = "Crea e modifica le sale della palestra",
    )

    val Abbonamenti = AppDestination(
        screen = Screens.Abbonamenti,
        label = "Abbonamenti",
        group = "Offerta",
        icon = Icons.Filled.CardMembership,
        access = AccessPolicy.roles(Ruolo.GESTORE),
        description = "Configura abbonamenti e sale associate",
    )

    val PianiAPunti = AppDestination(
        screen = Screens.PianiAPunti,
        label = "Piani a punti",
        group = "Offerta",
        icon = Icons.Filled.Loyalty,
        access = AccessPolicy.roles(Ruolo.GESTORE),
        description = "Configura i piani a punti",
    )

    val FasceOrarie = AppDestination(
        screen = Screens.FasceOrarieScreen,
        label = "Fasce orarie",
        group = "Spazi e attività",
        icon = Icons.Filled.Alarm,
        access = AccessPolicy.roles(Ruolo.GESTORE),
        description = "Definisci gli orari di apertura",
    )

    val Corsi = AppDestination(
        screen = Screens.CorsiScreen,
        label = "Corsi",
        group = "Spazi e attività",
        icon = Icons.Filled.Book,
        access = AccessPolicy.roles(Ruolo.GESTORE),
        description = "Pianifica i corsi in sala",
    )

    val Registrazione = AppDestination(
        screen = Screens.Registration,
        label = "Registrazione",
        group = "Utenti",
        icon = Icons.Filled.PersonAdd,
        access = AccessPolicy.guestsOr(Ruolo.GESTORE),
        description = "Crea un nuovo account o registra un utente",
    )

    val CertificatiReception = AppDestination(
        screen = Screens.CertificatiReception,
        label = "Iscritti e certificati",
        icon = Icons.Filled.People,
        access = AccessPolicy.roles(Ruolo.RECEPIONIST),
        description = "Cerca gli iscritti e consulta i certificati.",
        action = "Apri elenco",
    )

    val LogAccesso = AppDestination(
        screen = Screens.LogAccesso,
        label = "Registrazione accesso",
        icon = Icons.Filled.Badge,
        access = AccessPolicy.roles(Ruolo.RECEPIONIST),
        description = "Seleziona un iscritto per matricola.",
        action = "Registra ingresso",
    )

    val Login = AppDestination(
        screen = Screens.Login,
        label = "Login",
        icon = Icons.AutoMirrored.Filled.Login,
        access = AccessPolicy.guestsOr(),
        description = "Accedi al tuo account",
    )

    /** Pagina raggiunta dalla reception, non mostrata nei menù. */
    val UploadCertificato = AppDestination(
        screen = Screens.UploadCertificatoMedicoScreen,
        label = "Carica certificato medico",
        icon = Icons.Filled.Upload,
        access = AccessPolicy.roles(Ruolo.RECEPIONIST),
        surfaces = emptySet(),
    )

    /** Ordine di visualizzazione nel menù laterale e nella home. */
    val all: List<AppDestination> = listOf(
        Home,
        CertificatoMedico,
        ModificaProfilo,
        CreazioneSala,
        Corsi,
        FasceOrarie,
        Abbonamenti,
        PianiAPunti,
        Registrazione,
        LogAccesso,
        CertificatiReception,
        Login,
        UploadCertificato,
    )

    fun visibleFor(
        user: User?,
        surface: NavSurface,
        testing: Boolean = false,
    ): List<AppDestination> =
        all.filter { surface in it.surfaces && it.access.allows(user, testing) }

    fun accessFor(screen: Screens): AccessPolicy =
        all.firstOrNull { it.screen == screen }?.access ?: AccessPolicy.Authenticated
}
