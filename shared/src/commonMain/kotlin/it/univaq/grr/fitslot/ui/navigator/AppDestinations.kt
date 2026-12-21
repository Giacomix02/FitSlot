package it.univaq.grr.fitslot.ui.navigator

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import it.univaq.grr.fitslot.Screens
import it.univaq.grr.fitslot.domain.models.Ruolo

internal data class AppDestination(
    val screen: Screens,
    val label: String,
    val icon: ImageVector,
    val group: String? = null,
    val description: String = "",
    val action: String? = null,
)

internal object AppDestinations {
    val home = AppDestination(Screens.Home, "Home", Icons.Filled.Home)
    val login = AppDestination(Screens.Login, "Login", Icons.AutoMirrored.Filled.Login, description = "Accedi al tuo account")
    val accesso = AppDestination(
        Screens.LogAccesso, "Registrazione accesso", Icons.Filled.Badge,
        description = "Seleziona un iscritto per matricola.", action = "Registra ingresso",
    )
    val certificato = AppDestination(
        Screens.CertificatoMedico, "Il mio certificato medico", Icons.Filled.MedicalServices,
        description = "Consulta il tuo certificato medico.", action = "Apri certificato",
    )

    private const val spazi = "Spazi e attività"
    private const val offerta = "Offerta"
    private const val utenti = "Utenti"
    val gruppiGestore = listOf(spazi, offerta, utenti)

    private val gestore = listOf(
        AppDestination(Screens.CreazioneSala, "Sale", Icons.Filled.Domain, spazi),
        AppDestination(Screens.CorsiScreen, "Corsi", Icons.Filled.Book, spazi),
        AppDestination(Screens.FasceOrarieScreen, "Fasce orarie", Icons.Filled.Alarm, spazi),
        AppDestination(Screens.Abbonamenti, "Abbonamenti", Icons.Filled.CardMembership, offerta),
        AppDestination(Screens.PianiAPunti, "Piani a punti", Icons.Filled.Loyalty, offerta),
        AppDestination(Screens.Registration, "Registra utente", Icons.Filled.PersonAdd, utenti),
    )
    private val reception = listOf(
        accesso,
        AppDestination(
            Screens.CertificatiReception, "Iscritti e certificati", Icons.Filled.People,
            description = "Cerca gli iscritti e consulta i certificati.", action = "Apri elenco",
        ),
    )
    private val iscritto = listOf(
        certificato,
        AppDestination(
            Screens.ModificaProfiloIscritto, "Gestisci il tuo account", Icons.Filled.Edit,
            description = "Imposta il promemoria per la scadenza del certificato.", action = "Apri impostazioni",
        ),
    )
    private val ospite = listOf(
        AppDestination(Screens.Registration, "Registrazione", Icons.Filled.PersonAdd, description = "Crea un nuovo account"),
        login,
    )

    fun perRuolo(ruolo: Ruolo?) = when (ruolo) {
        Ruolo.GESTORE -> gestore
        Ruolo.RECEPIONIST -> reception
        Ruolo.ISCRITTO -> iscritto
        Ruolo.ALLENATORE -> emptyList()
        null -> ospite
    }

    fun menu(ruolo: Ruolo?, testing: Boolean) = listOf(home) + if (testing) {
        (iscritto + gestore + reception + perRuolo(ruolo)).distinctBy { it.screen }
    } else {
        perRuolo(ruolo)
    }
}
