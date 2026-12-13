package it.univaq.grr.fitslot.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import it.univaq.grr.fitslot.data.local.entity.UserEntity
import it.univaq.grr.fitslot.data.local.entity.CertificatoMedicoEntity

@Dao
interface CertificatoMedicoDAO {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(certificatoMedico: CertificatoMedicoEntity): Long

    @Update
    suspend fun update(certificatoMedico: CertificatoMedicoEntity)

    // get certificatoMedico tramite user ID
    // Confronta cronologicamente sia le date ISO sia i millisecondi del DatePicker.
    @Query("""SELECT * FROM certificato_medico WHERE user_id = :userId
        ORDER BY CASE WHEN instr(scadenza, '-') > 0 THEN julianday(scadenza)
        ELSE julianday(CAST(scadenza AS INTEGER) / 1000, 'unixepoch') END DESC, id DESC LIMIT 1""")
    suspend fun getByUserId(userId: Long): CertificatoMedicoEntity?

    // get certificatoMedico by ID
    @Query("SELECT * FROM certificato_medico WHERE id = :id")
    suspend fun getById(id: Long): CertificatoMedicoEntity?

    // Prendo tutti gli iscritti con il certificato medico scaduto
    @Query("""
    SELECT u.* FROM user AS u
    JOIN certificato_medico AS cm
        ON cm.id = (
            SELECT cm2.id
            FROM certificato_medico AS cm2
            WHERE cm2.user_id = u.id
            ORDER BY CASE
                WHEN instr(cm2.scadenza, '-') > 0 THEN julianday(cm2.scadenza)
                ELSE julianday(CAST(cm2.scadenza AS INTEGER) / 1000, 'unixepoch')
            END DESC, cm2.id DESC
            LIMIT 1
        )
    WHERE CASE
        WHEN instr(cm.scadenza, '-') > 0 THEN julianday(cm.scadenza)
        ELSE julianday(CAST(cm.scadenza AS INTEGER) / 1000, 'unixepoch')
    END < julianday('now', 'start of day')
""")
    suspend fun getUsersCertificatoScaduto(): List<UserEntity>


    // Prendo tutti gli iscritti il cui certificato medico scade fra
    // giorni_avviso_scadenza_certificato giorni da oggi (valore per-utente)
    @Query("""
    SELECT u.* FROM user AS u
    JOIN certificato_medico AS cm
        ON cm.id = (
            SELECT cm2.id
            FROM certificato_medico AS cm2
            WHERE cm2.user_id = u.id
            ORDER BY CASE
                WHEN instr(cm2.scadenza, '-') > 0 THEN julianday(cm2.scadenza)
                ELSE julianday(CAST(cm2.scadenza AS INTEGER) / 1000, 'unixepoch')
            END DESC, cm2.id DESC
            LIMIT 1
        )
    WHERE CASE
        WHEN instr(cm.scadenza, '-') > 0 THEN julianday(cm.scadenza)
        ELSE julianday(CAST(cm.scadenza AS INTEGER) / 1000, 'unixepoch')
    END >= julianday('now', 'start of day') + u.giorni_avviso_scadenza_certificato
    AND CASE
        WHEN instr(cm.scadenza, '-') > 0 THEN julianday(cm.scadenza)
        ELSE julianday(CAST(cm.scadenza AS INTEGER) / 1000, 'unixepoch')
    END < julianday('now', 'start of day') + u.giorni_avviso_scadenza_certificato + 1
""")
    suspend fun getUsersCertificatoInScadenza(): List<UserEntity>


}