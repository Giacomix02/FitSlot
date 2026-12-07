package it.univaq.grr.fitslot.domain.models

import it.univaq.grr.fitslot.data.local.entity.FasciaOrariaEntity
import it.univaq.grr.fitslot.domain.models.generic.DomainModel
import java.time.Duration
import java.time.LocalDateTime

data class FasciaOraria(
    override val id: Long = 0,
    var orarioInizio: LocalDateTime = LocalDateTime.now(),
    var orarioFine: LocalDateTime = LocalDateTime.now().plusHours(2),

) : DomainModel(id){
    val durata: Int
        get() = Duration.between(orarioInizio, orarioFine).toMinutes().toInt()

    /**
     * Due fasce si sovrappongono quando una inizia prima che l'altra finisca.
     * Una fascia che inizia esattamente quando l'altra termina non è in conflitto.
     */
    fun siSovrapponeCon(altra: FasciaOraria): Boolean =
        orarioInizio < altra.orarioFine && orarioFine > altra.orarioInizio

    init {
        require(durata > 0) { "Orari devono essere cronologicamente sensati" }
        require(durata < DURATA_MASSIMA_ORE*60) { "Durata deve essere minore di $DURATA_MASSIMA_ORE" }
    }

    companion object {
        // Define the global constraint here
        // Example: Max duration is 4 hours
        const val DURATA_MASSIMA_ORE = 4
    }

    override fun toEntity(): FasciaOrariaEntity {
        return FasciaOrariaEntity(this.id, this.orarioInizio.toString(), this.orarioFine.toString())
    }

}
