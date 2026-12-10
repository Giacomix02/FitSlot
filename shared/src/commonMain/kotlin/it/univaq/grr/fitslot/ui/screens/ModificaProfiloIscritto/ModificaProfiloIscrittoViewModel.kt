package it.univaq.grr.fitslot.ui.screens.ModificaProfiloIscritto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.univaq.grr.fitslot.domain.repository.UserRepository
import it.univaq.grr.fitslot.utils.GestioneUserLocalStorage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


class ModificaProfiloIscrittoViewModel(
    private val userRepository: UserRepository,
) : ViewModel() {

    var errorMessage by mutableStateOf<String?>(null)

    val giorniDiAvviso = flow<Long?> {
        val user = GestioneUserLocalStorage.getCurrentUser()
        if (user == null) {
            emit(null)
            return@flow
        }
        emitAll(userRepository.getGiorniAvvisoScadenzaCertificato(user.id))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    fun saveGiorniAvviso(giorni: String, onSuccess: () -> Unit) {

        viewModelScope.launch {
            val user = GestioneUserLocalStorage.getCurrentUser()

            if(user == null) {
                errorMessage = "L'Utente non ha effettuato il login"
                return@launch
            }
            if(giorni.isNotBlank()) {
                try{
                    val newGiorni = giorni.toLong()
                    val response = userRepository.updateGiorniAvvisoScadenzaCertificato(user.id,newGiorni)
                    if(response == 1){
                        val newUser = userRepository.getUserById(user.id)
                        if(newUser != null && GestioneUserLocalStorage.updateUserLocalStorage(newUser)) {
                            errorMessage = null
                            onSuccess()
                        }else{
                            errorMessage = "Errore nel salvataggio del Local Storage"
                        }
                    }else{
                        errorMessage = "Si è verificato un errore nel salvataggio"
                    }
                }catch (e : NumberFormatException){
                    errorMessage = "Inserisci un formato numerico intero"
                }
            }else{
                errorMessage = "Non lasciare bianco il campo"
            }
        }


    }


}