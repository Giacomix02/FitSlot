package it.univaq.grr.fitslot.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import it.univaq.grr.fitslot.data.local.entity.*
import it.univaq.grr.fitslot.domain.models.*

@Dao
abstract class IscrizioneDao {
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

    @Query("SELECT * FROM servizi_piano WHERE utenteId = :utente AND pianoId = :piano")
    abstract suspend fun costi(utente: Long, piano: Long): List<ServizioPianoEntity>

    @Insert abstract suspend fun inserisciAbbonamento(iscrizione: IscrizioneAbbonamentoEntity)
    @Insert abstract suspend fun inserisciPiano(iscrizione: IscrizionePianoAPuntiEntity)
    @Insert abstract suspend fun inserisciServizi(servizi: List<ServizioPianoEntity>)
    @Query("""
        UPDATE iscrizioni_piani_a_punti SET ingressiResidui = ingressiResidui - :costo
        WHERE utenteId = :utente AND pianoId = :piano AND ingressiResidui - ingressiPrenotati >= :costo
    """)
    abstract suspend fun scalaIngressi(utente: Long, piano: Long, costo: Int): Int

}
