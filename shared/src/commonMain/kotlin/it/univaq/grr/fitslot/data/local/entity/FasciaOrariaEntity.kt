package it.univaq.grr.fitslot.data.local.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import it.univaq.grr.fitslot.data.local.entity.generic.GenericEntity
import it.univaq.grr.fitslot.data.mapper.FasciaOrariaMapper
import it.univaq.grr.fitslot.domain.models.FasciaOraria

@Entity(tableName = "fascia_oraria", indices = [Index(value = ["orarioInizio", "orarioFine" ], unique = true)])
data class FasciaOrariaEntity(

    @PrimaryKey(autoGenerate = true)
    override val id: Long,
    var orarioInizio: String, var orarioFine: String): GenericEntity() {

    override fun toDomain(): FasciaOraria = FasciaOrariaMapper.toDomain(this)
}

