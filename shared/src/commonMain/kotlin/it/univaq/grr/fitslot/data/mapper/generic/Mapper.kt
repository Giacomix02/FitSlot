package it.univaq.grr.fitslot.data.mapper.generic

import it.univaq.grr.fitslot.data.local.entity.generic.GenericEntity
import it.univaq.grr.fitslot.domain.models.generic.DomainModel


/**
 * Deve essere implementato nel companion object del mapper
 */
interface Mapper <T: DomainModel, E: GenericEntity>{

    fun toDomain(entity: E): T
    fun toEntity(model: T): E
}