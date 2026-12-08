package it.univaq.grr.fitslot.domain.models

data class PianoReception(
    val id: Long, val nome: String, val prezzo: Long, val durata: Int,
    val ingressi: Int, val aIngressi: Boolean
)

data class IscrizioneReception(
    val id: Long, val nome: String, val prezzo: Long, val inizio: Long?,
    val fine: Long?, val residui: Int?, val aIngressi: Boolean
)

data class ServizioReception(val id: Long, val nome: String, val corso: Boolean, val fasciaId: Long?)
data class CostoServizio(val servizio: ServizioReception, val costo: Int)

data class AccessoServizio(val iscrizione: IscrizioneReception, val servizio: ServizioReception)
