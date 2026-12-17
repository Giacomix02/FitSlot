package it.univaq.grr.fitslot.data.repository

import androidx.room3.immediateTransaction
import androidx.room3.useWriterConnection
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.local.entity.*
import it.univaq.grr.fitslot.domain.models.*
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class ReceptionRepository(private val database: AppDatabase) {
    private val catalogoDao = database.catalogoDao()
    private val iscrizioniDao = database.iscrizioneDao()
    private val pagamentoDao = database.pagamentoDao()

    suspend fun piani() = catalogoDao.piani()
    suspend fun iscrizioni(utente: Long) = iscrizioniDao.iscrizioni(utente)
    suspend fun servizi() = catalogoDao.servizi()
    private suspend fun costi(utente: Long, piano: Long) = iscrizioniDao.costi(utente, piano)
    suspend fun totalePagato(utente: Long, piano: Long, aIngressi: Boolean) =
        pagamentoDao.totalePagato(utente, piano, aIngressi)

    suspend fun serviziInclusi(utente: Long, piano: Long): List<CostoServizio> {
        val servizi = servizi()
        return costi(utente, piano).mapNotNull { costo ->
            servizi.firstOrNull { it.id == costo.servizioId && it.corso == costo.corso }
                ?.let { CostoServizio(it, costo.costoIngressi) }
        }
    }

    suspend fun verificaAccesso(
        utente: Long, iscrizione: IscrizioneReception, servizio: ServizioReception, ora: Long
    ): String {
        val corrente = iscrizioni(utente).firstOrNull {
            it.id == iscrizione.id && it.aIngressi == iscrizione.aIngressi
        } ?: return "Accesso non consentito: abbonamento non trovato"
        val motivi = mutableListOf<String>()
        if (corrente.aIngressi) {
            val costo = costi(utente, corrente.id).firstOrNull {
                it.servizioId == servizio.id && it.corso == servizio.corso
            }?.costoIngressi
            if (costo == null) motivi.add("servizio escluso dal piano")
            if (corrente.residui == null) motivi.add("saldo non disponibile")
            if (costo != null && corrente.residui != null && corrente.residui < costo) {
                motivi.add("ingressi insufficienti")
            }
        } else {
            if (corrente.inizio == null || corrente.fine == null || ora < corrente.inizio || ora >= corrente.fine) {
                motivi.add("abbonamento fuori validità")
            }
            val incluso = if (servizio.corso) catalogoDao.includeCorso(corrente.id, servizio.id)
                else catalogoDao.includeSala(corrente.id, servizio.id)
            if (!incluso) motivi.add("servizio escluso dall’abbonamento")
        }
        if (servizio.corso) {
            val fascia = servizio.fasciaId?.let { catalogoDao.fasciaServizio(it) }
            val adesso = LocalDateTime.ofInstant(Instant.ofEpochMilli(ora), ZoneId.systemDefault())
            if (fascia == null || adesso < LocalDateTime.parse(fascia.orarioInizio) ||
                adesso >= LocalDateTime.parse(fascia.orarioFine)) {
                motivi.add("fuori dalla fascia oraria del corso")
            }
        }
        return if (motivi.isEmpty()) "Accesso consentito" else "Accesso non consentito: ${motivi.joinToString(", ")}"
    }
    suspend fun assegna(utente: Long, piano: PianoReception, costi: List<CostoServizio>, ora: Long) = database.useWriterConnection { writer ->
        writer.immediateTransaction {
            val scelto = piani().firstOrNull { it.id == piano.id && it.aIngressi == piano.aIngressi }
            requireNotNull(scelto) { "Il piano non è più disponibile" }
            require(iscrizioni(utente).none { it.id == scelto.id && it.aIngressi == scelto.aIngressi }) {
                "Questo piano è già assegnato all’iscritto"
            }
            if (scelto.aIngressi) {
                require(costi.isNotEmpty() && costi.all { it.costo > 0 }) { "Indica almeno un servizio e il suo costo in ingressi" }
                iscrizioniDao.inserisciPiano(IscrizionePianoAPuntiEntity(utente, scelto.id, scelto.ingressi, scelto.prezzo))
                iscrizioniDao.inserisciServizi(costi.map {
                    ServizioPianoEntity(utente, scelto.id, it.servizio.id, it.servizio.corso, it.costo)
                })
            } else {
                iscrizioniDao.inserisciAbbonamento(IscrizioneAbbonamentoEntity(
                    utente, scelto.id, ora, ora + scelto.durata * 86_400_000L, scelto.prezzo
                ))
            }
        }
    }

    suspend fun registraAccesso(utente: Long, iscrizione: IscrizioneReception, servizio: ServizioReception, ora: Long) = database.useWriterConnection { writer ->
        writer.immediateTransaction {
            val esito = verificaAccesso(utente, iscrizione, servizio, ora)
            require(esito == "Accesso consentito") { esito }
            if (iscrizione.aIngressi) {
                val costo = costi(utente, iscrizione.id).first {
                    it.servizioId == servizio.id && it.corso == servizio.corso
                }.costoIngressi
                check(iscrizioniDao.scalaIngressi(utente, iscrizione.id, costo) == 1) { "Ingressi insufficienti" }
            }
            database.logAccessoDao().insert(LogAccessoEntity(userId = utente, timestamp = ora))
            Unit
        }
    }

    suspend fun registraPagamento(utente: Long, iscrizione: IscrizioneReception, importo: Long, ora: Long) = database.useWriterConnection { writer ->
        writer.immediateTransaction {
            val corrente = iscrizioni(utente).firstOrNull { it.id == iscrizione.id && it.aIngressi == iscrizione.aIngressi }
            requireNotNull(corrente) { "Abbonamento non trovato" }
            val residuo = corrente.prezzo - totalePagato(utente, corrente.id, corrente.aIngressi)
            require(importo in 1..residuo) { "Inserisci un importo positivo che non superi il residuo" }
            pagamentoDao.inserisciPagamento(PagamentoEntity(utente, corrente.id, corrente.aIngressi, importo, ora))
        }
    }
}
