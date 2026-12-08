package it.univaq.grr.fitslot.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import it.univaq.grr.fitslot.data.local.entity.*
import it.univaq.grr.fitslot.domain.models.*

@Dao
abstract class PagamentoDao {
    @Insert abstract suspend fun inserisciPagamento(pagamento: PagamentoEntity)

    @Query("SELECT COALESCE(SUM(importoCentesimi), 0) FROM pagamenti WHERE utenteId = :utente AND pianoId = :piano AND aIngressi = :aIngressi")
    abstract suspend fun totalePagato(utente: Long, piano: Long, aIngressi: Boolean): Long
}
