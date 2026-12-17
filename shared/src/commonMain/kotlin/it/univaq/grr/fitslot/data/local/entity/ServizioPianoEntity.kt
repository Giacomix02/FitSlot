package it.univaq.grr.fitslot.data.local.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey

@Entity(
    tableName = "servizi_piano",
    primaryKeys = ["utenteId", "pianoId", "servizioId", "corso"],
    foreignKeys = [ForeignKey(
        entity = IscrizionePianoAPuntiEntity::class,
        parentColumns = ["utenteId", "pianoId"],
        childColumns = ["utenteId", "pianoId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class ServizioPianoEntity(
    val utenteId: Long, val pianoId: Long, val servizioId: Long,
    val corso: Boolean, val costoIngressi: Int
)
