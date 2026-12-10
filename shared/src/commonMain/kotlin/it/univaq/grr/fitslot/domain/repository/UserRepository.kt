package it.univaq.grr.fitslot.domain.repository

import it.univaq.grr.fitslot.domain.models.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getUserByEmail(email: String): User?
    suspend fun getUserById(id: Long): User?

    suspend fun userLogin(email: String, password: String): User?

    suspend fun userRegistration(user: User): Long

    suspend fun getAllIscritti(): List<User>

    fun getGiorniAvvisoScadenzaCertificato(id: Long): Flow<Long>

    suspend fun updateGiorniAvvisoScadenzaCertificato(id: Long, giorni: Long): Int

}