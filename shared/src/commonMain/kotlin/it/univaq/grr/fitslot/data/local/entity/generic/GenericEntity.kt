package it.univaq.grr.fitslot.data.local.entity.generic

import it.univaq.grr.fitslot.domain.models.generic.DomainModel


abstract class GenericEntity(
    open val id: Long = 0
) {
    abstract fun toDomain(): DomainModel
}