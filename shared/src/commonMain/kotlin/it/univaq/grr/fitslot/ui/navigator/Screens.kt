package it.univaq.grr.fitslot.ui.navigator

import kotlinx.serialization.Serializable

/**
 * Destinazioni type-safe dell'applicazione.
 *
 * @see [https://medium.com/@csabhionline/type-safe-navigation-in-kmp-cmp-950887dad65a]
 */
@Serializable
sealed class Screens {
    @Serializable
    data object Home : Screens()

    @Serializable
    data object Login : Screens()

    @Serializable
    data object CorsiScreen : Screens()

    @Serializable
    data object CreazioneSala : Screens()

    @Serializable
    data object FasceOrarieScreen : Screens()

    @Serializable
    data object Abbonamenti : Screens()

    @Serializable
    data object PianiAPunti : Screens()

    @Serializable
    data object LogAccesso : Screens()

    @Serializable
    data object Registration : Screens()

    @Serializable
    data object UploadCertificatoMedicoScreen : Screens()

    @Serializable
    data object CertificatoMedico : Screens()

    @Serializable
    data object CertificatiReception : Screens()

    @Serializable
    data object ModificaProfiloIscritto : Screens()
}
