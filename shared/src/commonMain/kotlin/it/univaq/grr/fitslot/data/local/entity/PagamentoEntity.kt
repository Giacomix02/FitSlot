package it.univaq.grr.fitslot.data.local.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "pagamenti")
data class PagamentoEntity(
    val utenteId: Long,
    val pianoId: Long,
    val aIngressi: Boolean,
    val importoCentesimi: Long,
    val dataMillis: Long,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)
