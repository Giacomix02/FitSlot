package it.univaq.grr.fitslot.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import it.univaq.grr.fitslot.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    //UserEntity è nullable, quindi se non trova l'utente ritorna null, altrimenti ritorna l'utente

    @Query("SELECT * FROM user WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM user WHERE id = :id")
    suspend fun getUserById(id: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM user WHERE ruolo='ISCRITTO'")
    suspend fun getAllIscritti(): List<UserEntity>

    @Query("SELECT giorni_avviso_scadenza_certificato FROM user WHERE id = :id")
    fun getGiorniAvvisoScadenzaCertificato(id: Long): Flow<Long>

    @Query("UPDATE user SET giorni_avviso_scadenza_certificato = :tempo WHERE id = :id")
    suspend fun updateGiorniAvvisoScadenzaCertificato(id: Long, tempo: Long): Int
}