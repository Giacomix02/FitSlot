package it.univaq.grr.fitslot.ui.screens.LogIngresso

import androidx.lifecycle.ViewModel
import it.univaq.grr.fitslot.data.repository.ReceptionRepository
import it.univaq.grr.fitslot.domain.models.*

internal class AbbonamentiIscrittoViewModel(private val repository: ReceptionRepository) : ViewModel() {
    suspend fun piani() = repository.piani()
    suspend fun iscrizioni(utente: Long) = repository.iscrizioni(utente)
    suspend fun servizi() = repository.servizi()
    suspend fun serviziInclusi(utente: Long, piano: Long) = repository.serviziInclusi(utente, piano)
    suspend fun totalePagato(utente: Long, iscrizione: IscrizioneReception) =
        repository.totalePagato(utente, iscrizione.id, iscrizione.aIngressi)

    suspend fun assegna(utente: Long, piano: PianoReception, costi: List<CostoServizio>) =
        repository.assegna(utente, piano, costi, System.currentTimeMillis())

    suspend fun verificaAccesso(utente: Long, accesso: AccessoServizio) =
        repository.verificaAccesso(utente, accesso.iscrizione, accesso.servizio, System.currentTimeMillis())

    suspend fun registraPagamento(utente: Long, iscrizione: IscrizioneReception, importo: Long) =
        repository.registraPagamento(utente, iscrizione, importo, System.currentTimeMillis())
}
