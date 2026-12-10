package it.univaq.grr.fitslot.data.repository.generic

import it.univaq.grr.fitslot.data.local.dao.generic.GenericDao
import it.univaq.grr.fitslot.data.local.entity.generic.GenericEntity
import it.univaq.grr.fitslot.domain.models.generic.DomainModel

abstract class DatabaseRepository<T: DomainModel, E: GenericEntity > (val dao: GenericDao<E>) {

    suspend fun upsertAll(vararg items: T) {
        dao.upsertAll(*items.map { item -> item.toEntity() }.toTypedArray() as Array<E>)
    }

    suspend fun deleteAll(vararg items: T) {
        dao.deleteALl(*items.map { item -> item.toEntity() }.toTypedArray() as Array<E>)
    }
}