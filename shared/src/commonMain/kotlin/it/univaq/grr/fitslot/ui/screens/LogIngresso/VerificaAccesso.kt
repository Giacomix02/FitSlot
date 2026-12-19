package it.univaq.grr.fitslot.ui.screens.LogIngresso

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.univaq.grr.fitslot.domain.models.*
import it.univaq.grr.fitslot.ui.components.DropDownSelector
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun VerificaAccesso(
    utente: Long,
    viewModel: AbbonamentiIscrittoViewModel,
    onServizioSelezionato: (Boolean) -> Unit,
    onAbbonamentoAttivo: (Boolean) -> Unit = {},
    onAccessoVerificato: (AccessoServizio?) -> Unit
) {
    var iscrizioni by remember { mutableStateOf(emptyList<IscrizioneReception>()) }
    var servizi by remember { mutableStateOf(emptyList<ServizioReception>()) }
    var iscrizione by remember { mutableStateOf<IscrizioneReception?>(null) }
    var servizio by remember { mutableStateOf<ServizioReception?>(null) }
    var risultato by remember { mutableStateOf("") }
    var caricamento by remember { mutableStateOf(true) }
    var verificaInCorso by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val scelto = iscrizione

    LaunchedEffect(utente) {
        iscrizioni = viewModel.iscrizioni(utente)
        servizi = viewModel.servizi()
        val ora = System.currentTimeMillis()
        onAbbonamentoAttivo(iscrizioni.any { it.attivo(ora) })
        iscrizione = iscrizioni.firstOrNull { it.attivo(ora) } ?: iscrizioni.firstOrNull()
        caricamento = false
    }
    val inclusi by produceState(emptyList<CostoServizio>(), utente, scelto) {
        value = if (scelto?.aIngressi == true) viewModel.serviziInclusi(utente, scelto.id) else emptyList()
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (caricamento) {
            Text("Caricamento abbonamenti…")
            return@Column
        }
        if (iscrizioni.isEmpty()) {
            Text("Nessun abbonamento assegnato")
            return@Column
        }
        val ora = System.currentTimeMillis()
        DropDownSelector(
            iscrizioni, scelto, {
                iscrizione = it
                risultato = ""
                onAccessoVerificato(null)
            },
            "Abbonamento assegnato",
            itemLabel = { "${it.nome} · ${if (it.attivo(ora)) "Attivo" else "Non attivo"}" },
            enabled = !verificaInCorso
        )
        if (scelto == null) return@Column
        if (scelto.aIngressi) {
            Text(scelto.residui?.let { "Ingressi residui: $it" } ?: "Saldo ingressi non disponibile")
            inclusi.forEach { Text("${it.servizio.etichetta()} · ${it.costo} ingressi") }
        }
        DropDownSelector(servizi, servizio, {
            servizio = it
            risultato = ""
            onServizioSelezionato(true)
        }, "Servizio", itemLabel = { it.etichetta() }, enabled = !verificaInCorso)
        val daVerificare = servizio
        val costo = inclusi.firstOrNull { it.servizio == daVerificare }?.costo
        if (costo != null && scelto.residui != null) {
            Text(if (scelto.residui >= costo) "Saldo sufficiente" else "Saldo insufficiente")
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = daVerificare != null && !verificaInCorso, onClick = {
                if (daVerificare != null) {
                    verificaInCorso = true
                    onAccessoVerificato(null)
                    scope.launch {
                        try {
                            val accesso = AccessoServizio(scelto, daVerificare)
                            risultato = viewModel.verificaAccesso(utente, accesso)
                            onAccessoVerificato(accesso.takeIf { risultato == "Accesso consentito" })
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            risultato = e.message ?: "Verifica dell’accesso non riuscita"
                        } finally {
                            verificaInCorso = false
                        }
                    }
                }
            }) { Text("Verifica accesso") }
            if (daVerificare != null) {
                TextButton(enabled = !verificaInCorso, onClick = {
                    servizio = null
                    risultato = ""
                    onServizioSelezionato(false)
                }) { Text("Deseleziona servizio") }
            }
        }
        if (risultato.isNotBlank()) Text(risultato)
    }
}

private fun IscrizioneReception.attivo(ora: Long) =
    if (aIngressi) residui != null else inizio != null && fine != null && ora >= inizio && ora < fine

internal fun ServizioReception.etichetta() = "${if (corso) "Corso" else "Sala"}: $nome"
