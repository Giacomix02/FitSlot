package it.univaq.grr.fitslot.domain.repository

import it.univaq.grr.fitslot.domain.models.User

interface UserRepository {
    suspend fun getUserByEmail(email: String): User?
    suspend fun getUserById(id: Long): User?

    suspend fun userLogin(email: String, password: String): User?

    suspend fun userRegistration(user: User): Long

    suspend fun getAllIscritti(): List<User>

    suspend fun getGiorniAvvisoScadenzaCertificato(id: Long): Long

    suspend fun updateGiorniAvvisoScadenzaCertificato(id: Long, giorni: Long): Int

}