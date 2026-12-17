package it.univaq.grr.fitslot.utils

import it.univaq.grr.fitslot.data.exceptions.CertificatoMedicoNonTrovatoException
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.repository.CertificatoMedicoRepositoryImpl
import it.univaq.grr.fitslot.domain.repository.CertificatoMedicoRepository

suspend fun controlloScadenzaCertificatoIscritto() {
    val database = AppDatabase.create()
    val certificatoMedicoRepository: CertificatoMedicoRepository = CertificatoMedicoRepositoryImpl(
        certificatoMedicoDAO = database.certificatoMedicoDao(),
        userDao = database.userDao(),
    )

    val users = certificatoMedicoRepository.getUsersCertificatoInScadenza()

    val senderEmail = EnvRetriever.get("GMAIL_USER")
    val appPassword = EnvRetriever.get("GMAIL_APP_PASSWORD")

    if (senderEmail != null && appPassword != null) {
        for (user in users) {
            val certificato = try {
                certificatoMedicoRepository.getCertificatoMedicoByUser(user)
            } catch (_: CertificatoMedicoNonTrovatoException) {
                continue
            }

            EmailSender.sendScadenzaCertificatoMedicoIscritto(
                toEmail = user.email,
                username = user.username,
                dataScadenza = convertMillisToDate(certificato.scadenza),
                giorniResidui = user.giorniAvvisoScadenzaCertificato,
                senderEmail = senderEmail,
                appPassword = appPassword
            )
        }
    }
}
