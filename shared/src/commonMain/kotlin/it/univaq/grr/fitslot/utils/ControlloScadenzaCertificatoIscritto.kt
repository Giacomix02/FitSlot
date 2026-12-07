package it.univaq.grr.fitslot.utils

import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.local.dao.CertificatoMedicoDAO
import it.univaq.grr.fitslot.data.repository.CertificatoMedicoRepositoryImpl
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.domain.repository.CertificatoMedicoRepository
import it.univaq.grr.fitslot.domain.repository.UserRepository

suspend fun controlloScadenzaCertificatoIscritto() {
    val database = AppDatabase.create()
    val certificatoMedicoRepository: CertificatoMedicoRepository = CertificatoMedicoRepositoryImpl(
        certificatoMedicoDAO = database.certificatoMedicoDao(),
        userDao = database.userDao(),
    )

    var users = certificatoMedicoRepository.getUsersCertificatoInScadenza()

    val senderEmail = EnvRetriever.get("GMAIL_USER")
    val appPassword = EnvRetriever.get("GMAIL_APP_PASSWORD")

    if(senderEmail!=null && appPassword!=null) {
        for (user in users) {
            EmailSender.sendScadenzaCertificatoMedicoIscritto(user.email, user.username, senderEmail, appPassword)
        }
    }


}