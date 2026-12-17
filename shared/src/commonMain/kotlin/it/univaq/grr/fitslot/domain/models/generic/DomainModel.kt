package it.univaq.grr.fitslot.domain.models.generic

import it.univaq.grr.fitslot.data.local.entity.generic.GenericEntity

abstract class DomainModel(open val id: Long = 0) {
    abstract fun toEntity(): GenericEntity
}