package it.univaq.grr.fitslot.data.local.dao.generic

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Upsert
import it.univaq.grr.fitslot.data.local.entity.generic.GenericEntity

@Dao
interface GenericDao<E: GenericEntity> {

    @Upsert
    suspend fun upsertAll(vararg entities: E)

    @Delete
    suspend fun deleteALl(vararg entities: E): Int
}