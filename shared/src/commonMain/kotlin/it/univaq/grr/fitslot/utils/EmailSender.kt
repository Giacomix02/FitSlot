package it.univaq.grr.fitslot.utils

expect object EmailSender {
    suspend fun sendWelcomeEmail(toEmail: String, usernameWelcome: String, matricola: String, senderEmail: String, appPassword: String): Result<Unit>

    suspend fun sendScadenzaCertificatoMedicoIscritto(toEmail: String, username: String, dataScadenza: String, giorniResidui: Long, senderEmail: String, appPassword: String): Result<Unit>
}