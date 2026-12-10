package it.univaq.grr.fitslot.data.mapper

import it.univaq.grr.fitslot.data.local.entity.FasciaOrariaEntity
import it.univaq.grr.fitslot.data.mapper.generic.Mapper
import it.univaq.grr.fitslot.domain.models.FasciaOraria
import java.time.LocalDateTime

class FasciaOrariaMapper{
    companion object: Mapper<FasciaOraria, FasciaOrariaEntity> {
    override fun toDomain(entity: FasciaOrariaEntity): FasciaOraria{
        val orarioInizio = LocalDateTime.parse(entity.orarioInizio)
        val orarioFine = LocalDateTime.parse(entity.orarioFine)
        return FasciaOraria(entity.id, orarioInizio, orarioFine)
    }

    override fun toEntity(model: FasciaOraria) =
        FasciaOrariaEntity(model.id, model.orarioInizio.toString(), model.orarioFine.toString())

    }
}
