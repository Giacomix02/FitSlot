package it.univaq.grr.fitslot.data.repository

import it.univaq.grr.fitslot.data.local.LocalStorage
import it.univaq.grr.fitslot.data.local.dao.UserDao
import it.univaq.grr.fitslot.data.mapper.toDomain
import it.univaq.grr.fitslot.data.mapper.toEntity
import it.univaq.grr.fitslot.domain.exceptions.KeyAlreadyExistsException
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.domain.repository.UserRepository
import it.univaq.grr.fitslot.utils.GestioneUserLocalStorage
import it.univaq.grr.fitslot.utils.PasswordSecurity
import kotlinx.coroutines.flow.Flow


class UserRepositoryImpl(private val userDao: UserDao) : UserRepository {

    override suspend fun getUserByEmail(email: String): User? {
        val userEntity = userDao.getUserByEmail(email)
        return userEntity?.toDomain()
    }

    override suspend fun getUserById(id: Long): User? {
        val userEntity = userDao.getUserById(id)
        return userEntity?.toDomain()
    }

    override suspend fun userLogin(email: String, password: String): User? {
        val userEntity = userDao.getUserByEmail(email) ?: return null

        val isPasswordValid = PasswordSecurity.verifyPassword(
            password = password,
            saltBase64 = userEntity.salt,
            expectedHashBase64 = userEntity.password
        )


        if(isPasswordValid) {
            try {
                GestioneUserLocalStorage.aggiungiUserToLocalStorage(userEntity.toDomain())
                return userEntity.toDomain()
            }catch (e : KeyAlreadyExistsException){
                return null
            }

        }else return null
    }

    override suspend fun userRegistration(user: User): Long {
        val salt = PasswordSecurity.generateSalt()

        val userToSave = User(
            email = user.email,
            username = user.username,
            password = PasswordSecurity.hashPassword(user.password, salt),
            nome = user.nome,
            cognome = user.cognome,
            dataNascita = user.dataNascita,
            telefono = user.telefono,
            indirizzo = user.indirizzo,
            citta = user.citta,
            emailContatto = user.emailContatto,
            giorniAvvisoScadenzaCertificato = user.giorniAvvisoScadenzaCertificato,
            ruolo = user.ruolo
        )

        val registrationResult = userDao.insertUser(userToSave.toEntity(salt))
        return registrationResult
    }

    override suspend fun getAllIscritti(): List<User> {
        var listUsers = mutableListOf<User>()
        val listUsersEntity = userDao.getAllIscritti()
        for(userEntity in listUsersEntity){
            listUsers.add(userEntity.toDomain())
        }

        return listUsers
    }

    override fun getGiorniAvvisoScadenzaCertificato(id: Long): Flow<Long> {
        return userDao.getGiorniAvvisoScadenzaCertificato(id)
    }

    override suspend fun updateGiorniAvvisoScadenzaCertificato(id: Long, giorni: Long): Int{
        return userDao.updateGiorniAvvisoScadenzaCertificato(id, giorni)
    }

}