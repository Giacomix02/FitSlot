package it.univaq.grr.fitslot.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import it.univaq.grr.fitslot.data.local.entity.*
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

data class PianoReception(
    val id: Long, val nome: String, val prezzo: Long, val durata: Int,
    val ingressi: Int, val aIngressi: Boolean
)

data class IscrizioneReception(
    val id: Long, val nome: String, val prezzo: Long, val inizio: Long?,
    val fine: Long?, val residui: Int?, val aIngressi: Boolean
)

data class ServizioReception(val id: Long, val nome: String, val corso: Boolean, val fasciaId: Long?)
data class CostoServizio(val servizio: ServizioReception, val costo: Int)

@Dao
abstract class ReceptionDao {
    @Query("""
        SELECT id, nome, prezzoCentesimi AS prezzo, durataGiorni AS durata, 0 AS ingressi, 0 AS aIngressi FROM abbonamenti
        UNION ALL
        SELECT id, nome, prezzoCentesimi, 0, ingressiInclusi, 1 FROM piani_a_punti
        ORDER BY nome
    """)
    abstract suspend fun piani(): List<PianoReception>

    @Query("""
        SELECT a.id, a.nome, COALESCE(i.prezzoConcordato, a.prezzoCentesimi) AS prezzo,
            i.inizioMillis AS inizio, i.fineMillis AS fine, NULL AS residui, 0 AS aIngressi
        FROM abbonamenti a JOIN iscrizioni_abbonamenti i ON a.id = i.abbonamentoId WHERE i.utenteId = :utenteId
        UNION ALL
        SELECT p.id, p.nome, COALESCE(i.prezzoConcordato, p.prezzoCentesimi),
            NULL, NULL, i.ingressiResidui - i.ingressiPrenotati, 1
        FROM piani_a_punti p JOIN iscrizioni_piani_a_punti i ON p.id = i.pianoId WHERE i.utenteId = :utenteId
        ORDER BY nome
    """)
    abstract suspend fun iscrizioni(utenteId: Long): List<IscrizioneReception>

    @Query("SELECT id, nome, 0 AS corso, NULL AS fasciaId FROM sale UNION ALL SELECT id, name, 1, fasciaOrariaId FROM corso ORDER BY nome")
    abstract suspend fun servizi(): List<ServizioReception>

    @Query("SELECT * FROM fascia_oraria WHERE id = :id")
    abstract suspend fun fascia(id: Long): FasciaOrariaEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM sale_abbonamenti WHERE abbonamentoId = :piano AND salaId = :servizio)")
    abstract suspend fun includeSala(piano: Long, servizio: Long): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM corsi_abbonamenti WHERE abbonamentoId = :piano AND corsoId = :servizio)")
    abstract suspend fun includeCorso(piano: Long, servizio: Long): Boolean

    @Query("SELECT * FROM servizi_piano WHERE utenteId = :utente AND pianoId = :piano")
    abstract suspend fun costi(utente: Long, piano: Long): List<ServizioPianoEntity>

    @Insert abstract suspend fun inserisciAbbonamento(iscrizione: IscrizioneAbbonamentoEntity)
    @Insert abstract suspend fun inserisciPiano(iscrizione: IscrizionePianoAPuntiEntity)
    @Insert abstract suspend fun inserisciServizi(servizi: List<ServizioPianoEntity>)
    @Insert abstract suspend fun inserisciPagamento(pagamento: PagamentoEntity)

    @Query("SELECT COALESCE(SUM(importoCentesimi), 0) FROM pagamenti WHERE utenteId = :utente AND pianoId = :piano AND aIngressi = :aIngressi")
    abstract suspend fun totalePagato(utente: Long, piano: Long, aIngressi: Boolean): Long

    @Transaction
    open suspend fun assegna(utente: Long, piano: PianoReception, costi: List<CostoServizio>, ora: Long) {
        val scelto = piani().firstOrNull { it.id == piano.id && it.aIngressi == piano.aIngressi }
        requireNotNull(scelto) { "Il piano non è più disponibile" }
        require(iscrizioni(utente).none { it.id == scelto.id && it.aIngressi == scelto.aIngressi }) {
            "Questo piano è già assegnato all’iscritto"
        }
        if (scelto.aIngressi) {
            require(costi.isNotEmpty() && costi.all { it.costo > 0 }) { "Indica almeno un servizio e il suo costo in ingressi" }
            inserisciPiano(IscrizionePianoAPuntiEntity(utente, scelto.id, scelto.ingressi, scelto.prezzo))
            inserisciServizi(costi.map {
                ServizioPianoEntity(utente, scelto.id, it.servizio.id, it.servizio.corso, it.costo)
            })
        } else {
            inserisciAbbonamento(IscrizioneAbbonamentoEntity(
                utente, scelto.id, ora, ora + scelto.durata * 86_400_000L, scelto.prezzo
            ))
        }
    }

    @Query("""
        UPDATE iscrizioni_piani_a_punti SET ingressiResidui = ingressiResidui - :costo
        WHERE utenteId = :utente AND pianoId = :piano AND ingressiResidui - ingressiPrenotati >= :costo
    """)
    abstract suspend fun scalaIngressi(utente: Long, piano: Long, costo: Int): Int

    @Insert abstract suspend fun salvaAccesso(accesso: LogAccessoEntity)

    @Transaction
    open suspend fun registraAccesso(utente: Long, iscrizione: IscrizioneReception, servizio: ServizioReception, ora: Long) {
        val esito = verificaAccesso(utente, iscrizione, servizio, ora)
        require(esito == "Accesso consentito") { esito }
        if (iscrizione.aIngressi) {
            val costo = costi(utente, iscrizione.id).first {
                it.servizioId == servizio.id && it.corso == servizio.corso
            }.costoIngressi
            check(scalaIngressi(utente, iscrizione.id, costo) == 1) { "Ingressi insufficienti" }
        }
        salvaAccesso(LogAccessoEntity(userId = utente, timestamp = ora))
    }

    @Transaction
    open suspend fun registraPagamento(utente: Long, iscrizione: IscrizioneReception, importo: Long, ora: Long) {
        val corrente = iscrizioni(utente).firstOrNull { it.id == iscrizione.id && it.aIngressi == iscrizione.aIngressi }
        requireNotNull(corrente) { "Abbonamento non trovato" }
        val residuo = corrente.prezzo - totalePagato(utente, corrente.id, corrente.aIngressi)
        require(importo in 1..residuo) { "Inserisci un importo positivo che non superi il residuo" }
        inserisciPagamento(PagamentoEntity(utente, corrente.id, corrente.aIngressi, importo, ora))
    }
}

internal suspend fun ReceptionDao.verificaAccesso(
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
        val incluso = if (servizio.corso) includeCorso(corrente.id, servizio.id)
            else includeSala(corrente.id, servizio.id)
        if (!incluso) motivi.add("servizio escluso dall’abbonamento")
    }
    if (servizio.corso) {
        val fascia = servizio.fasciaId?.let { fascia(it) }
        val adesso = LocalDateTime.ofInstant(Instant.ofEpochMilli(ora), ZoneId.systemDefault())
        if (fascia == null || adesso < LocalDateTime.parse(fascia.orarioInizio) ||
            adesso >= LocalDateTime.parse(fascia.orarioFine)) {
            motivi.add("fuori dalla fascia oraria del corso")
        }
    }
    return if (motivi.isEmpty()) "Accesso consentito" else "Accesso non consentito: ${motivi.joinToString(", ")}"
}
