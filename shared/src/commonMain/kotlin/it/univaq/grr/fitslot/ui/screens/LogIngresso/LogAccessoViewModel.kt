package it.univaq.grr.fitslot.ui.screens.LogIngresso

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.univaq.grr.fitslot.data.exceptions.CertificatoMedicoNonTrovatoException
import it.univaq.grr.fitslot.domain.models.AccessoServizio
import it.univaq.grr.fitslot.data.repository.ReceptionRepository
import it.univaq.grr.fitslot.domain.models.LogAccesso
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.domain.repository.CertificatoMedicoRepository
import it.univaq.grr.fitslot.domain.repository.LogAccessoRepository
import it.univaq.grr.fitslot.domain.repository.UserRepository
import it.univaq.grr.fitslot.utils.MediaStorage
import it.univaq.grr.fitslot.utils.convertMillisToDate
import it.univaq.grr.fitslot.utils.isMillisBeforeToday
import it.univaq.grr.fitslot.utils.toImageBitmap
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LogAccessoScreenState(
    val showCertificato: Boolean = false,
    val certificatoUtenteId: Long? = null,
    val isCertificatoValido: Boolean = false,
    val certificatoImage: ImageBitmap? = null,
    val certificatoScadenza: String? = null
)

class LogAccessoViewModel(
    private val mediaStorage: MediaStorage,
    private val logAccessoRepository: LogAccessoRepository,
    private val userRepository: UserRepository,
    private val certificatoMedicoRepository: CertificatoMedicoRepository,
    private val receptionRepository: ReceptionRepository? = null
): ViewModel() {

    private var caricamentoCertificato: Job? = null

    val selectedUser = mutableStateOf<User?>(null)

    var error by mutableStateOf(false)

    val iscritti = mutableStateListOf<User>()

    var textErrore by mutableStateOf("Azione non consentita")

    val uiState: StateFlow<LogAccessoScreenState> field = MutableStateFlow(LogAccessoScreenState())

    init {
        getAllIscritti()
    }

    private fun getAllIscritti() {
        viewModelScope.launch {
            iscritti.clear()
            iscritti.addAll(userRepository.getAllIscritti())
        }
    }



    fun onMatricolaChanged() {
        azzeraCertificato()
        selectedUser.value = null
        error = false
        textErrore = "Azione non consentita"
    }

    fun onUserSelected(user: User) {
        azzeraCertificato()
        selectedUser.value = user
        error = false
        textErrore = "Azione non consentita"
    }

    fun onLog(accesso: AccessoServizio? = null, onSuccess: () -> Unit) {
        val user = selectedUser.value

        if (user == null) {
            error = true
            textErrore = "Seleziona una matricola"
            return
        }

        viewModelScope.launch {
            if (accesso != null && receptionRepository != null) {
                try {
                    receptionRepository.registraAccesso(user.id, accesso.iscrizione, accesso.servizio, System.currentTimeMillis())
                    onSuccess()
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    error = true
                    textErrore = e.message ?: "Errore durante la registrazione"
                }
                return@launch
            }
            val result = logAccessoRepository.insertAccesso(
                LogAccesso(
                    user = user,
                    timestamp = System.currentTimeMillis()
                )
            )

            if (result > 0) {
                onSuccess()
            } else {
                error = true
                textErrore = "Errore durante la registrazione"
            }
        }
    }

    fun setShowCertificato(show: Boolean) {
        uiState.update { it.copy(showCertificato = show) }
    }

    private fun azzeraCertificato() {
        caricamentoCertificato?.cancel()
        uiState.update { LogAccessoScreenState() }
    }

    fun bringUpCertificato(): Job {
        caricamentoCertificato?.cancel()
        return viewModelScope.launch {
            val user = selectedUser.value ?: return@launch
            val certificato = try {
                certificatoMedicoRepository.getCertificatoMedicoByUser(user)
            } catch (_: CertificatoMedicoNonTrovatoException) {
                if (selectedUser.value?.id == user.id) {
                    error = true
                    textErrore = "Nessun certificato medico trovato per l’utente selezionato"
                }
                return@launch
            }
            if (selectedUser.value?.id != user.id) return@launch

            uiState.update {
                it.copy(
                    showCertificato = true,
                    certificatoUtenteId = user.id,
                    certificatoScadenza = convertMillisToDate(certificato.scadenza),
                    isCertificatoValido = certificato.scadenza.isMillisBeforeToday()
                )
            }

            val immagine = mediaStorage.retrieveImage(certificato.path).getOrNull()?.toImageBitmap()
            if (selectedUser.value?.id == user.id) {
                uiState.update { it.copy(certificatoImage = immagine) }
            }
        }.also { caricamentoCertificato = it }
    }
}
