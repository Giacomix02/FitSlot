package it.univaq.grr.fitslot.data.local

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

internal val migrazioneReception = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE `iscrizioni_abbonamenti` ADD COLUMN `inizioMillis` INTEGER DEFAULT NULL")
        connection.execSQL("ALTER TABLE `iscrizioni_abbonamenti` ADD COLUMN `fineMillis` INTEGER DEFAULT NULL")
        connection.execSQL("ALTER TABLE `iscrizioni_abbonamenti` ADD COLUMN `prezzoConcordato` INTEGER DEFAULT NULL")
        connection.execSQL("ALTER TABLE `iscrizioni_piani_a_punti` ADD COLUMN `ingressiResidui` INTEGER DEFAULT NULL")
        connection.execSQL("ALTER TABLE `iscrizioni_piani_a_punti` ADD COLUMN `prezzoConcordato` INTEGER DEFAULT NULL")
        connection.execSQL("ALTER TABLE `iscrizioni_piani_a_punti` ADD COLUMN `ingressiPrenotati` INTEGER NOT NULL DEFAULT 0")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `pagamenti` (`utenteId` INTEGER NOT NULL, `pianoId` INTEGER NOT NULL, `aIngressi` INTEGER NOT NULL, `importoCentesimi` INTEGER NOT NULL, `dataMillis` INTEGER NOT NULL, `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `servizi_piano` (`utenteId` INTEGER NOT NULL, `pianoId` INTEGER NOT NULL, `servizioId` INTEGER NOT NULL, `corso` INTEGER NOT NULL, `costoIngressi` INTEGER NOT NULL, PRIMARY KEY(`utenteId`, `pianoId`, `servizioId`, `corso`), FOREIGN KEY(`utenteId`, `pianoId`) REFERENCES `iscrizioni_piani_a_punti`(`utenteId`, `pianoId`) ON UPDATE NO ACTION ON DELETE CASCADE )")
    }
}
