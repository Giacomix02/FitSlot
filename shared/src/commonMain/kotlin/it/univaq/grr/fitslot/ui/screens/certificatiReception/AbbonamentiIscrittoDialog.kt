package it.univaq.grr.fitslot.ui.screens.certificatiReception

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.univaq.grr.fitslot.domain.models.*
import it.univaq.grr.fitslot.ui.components.DropDownSelector
import it.univaq.grr.fitslot.ui.screens.LogIngresso.AbbonamentiIscrittoViewModel
import it.univaq.grr.fitslot.ui.screens.LogIngresso.etichetta
import it.univaq.grr.fitslot.utils.prezzoInCentesimi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun AbbonamentiIscrittoDialog(
    utente: Long,
    onClose: () -> Unit,
    viewModel: AbbonamentiIscrittoViewModel
) {
    var piani by remember { mutableStateOf(emptyList<PianoReception>()) }
    var iscrizioni by remember { mutableStateOf(emptyList<IscrizioneReception>()) }
    var servizi by remember { mutableStateOf(emptyList<ServizioReception>()) }
    var piano by remember { mutableStateOf<PianoReception?>(null) }
    var iscrizione by remember { mutableStateOf<IscrizioneReception?>(null) }
    var servizio by remember { mutableStateOf<ServizioReception?>(null) }
    var costi by remember { mutableStateOf(emptyMap<ServizioReception, String>()) }
    var costo by remember { mutableStateOf("") }
    var importo by remember { mutableStateOf("") }
    var pagato by remember { mutableStateOf(0L) }
    var messaggio by remember { mutableStateOf("") }
    var inCorso by remember { mutableStateOf(false) }
    var assegna by remember { mutableStateOf(false) }
    var aggiornamento by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val scelto = iscrizione

    LaunchedEffect(utente, aggiornamento) {
        piani = viewModel.piani()
        iscrizioni = viewModel.iscrizioni(utente)
        servizi = viewModel.servizi()
    }
    LaunchedEffect(utente, scelto, aggiornamento) {
        pagato = if (scelto == null) 0 else viewModel.totalePagato(utente, scelto)
    }

    fun esegui(azione: suspend () -> Unit) {
        if (inCorso) return
        inCorso = true
        messaggio = ""
        scope.launch {
            try {
                azione()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                messaggio = e.message ?: "Operazione non riuscita"
            } finally {
                inCorso = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Abbonamenti dell’iscritto") },
        text = {
            Column(
                Modifier.heightIn(max = 510.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { assegna = !assegna; messaggio = "" }, enabled = !inCorso) {
                    Text(if (assegna) "Torna agli abbonamenti" else "Assegna piano")
                }
                if (assegna) {
                    DropDownSelector(piani, piano, { piano = it; servizio = null; costi = emptyMap(); costo = "" },
                        "Piano a catalogo", itemLabel = { it.nome })
                    if (piano?.aIngressi == true) {
                        DropDownSelector(servizi, servizio, { servizio = it; costo = costi[it].orEmpty() },
                            "Servizio da includere", itemLabel = { it.etichetta() })
                        OutlinedTextField(costo, { costo = it }, label = { Text("Costo in ingressi") }, singleLine = true)
                        val servizioScelto = servizio
                        Button(enabled = servizioScelto != null && (costo.toIntOrNull() ?: 0) > 0, onClick = {
                            if (servizioScelto != null) costi = costi + (servizioScelto to costo)
                            servizio = null
                            costo = ""
                        }) { Text("Includi servizio") }
                        costi.forEach { (voce, numero) -> Text("${voce.etichetta()} · $numero ingressi") }
                    }
                    val daAssegnare = piano
                    Button(enabled = daAssegnare != null && !inCorso, onClick = {
                        if (daAssegnare != null) esegui {
                            viewModel.assegna(utente, daAssegnare, costi.map { CostoServizio(it.key, it.value.toInt()) })
                            aggiornamento++
                            iscrizione = viewModel.iscrizioni(utente).first {
                                it.id == daAssegnare.id && it.aIngressi == daAssegnare.aIngressi
                            }
                            servizio = null
                            assegna = false
                            messaggio = "Piano assegnato"
                        }
                    }) { Text("Conferma assegnazione") }
                } else {
                    if (iscrizioni.isEmpty()) Text("Nessun abbonamento assegnato")
                    DropDownSelector(iscrizioni, scelto, { iscrizione = it; importo = ""; messaggio = "" },
                        "Abbonamento assegnato", itemLabel = { it.nome })
                    if (scelto != null) {
                        Text("Pagato: ${euro(pagato)} · Da pagare: ${euro(scelto.prezzo - pagato)}")
                        OutlinedTextField(importo, { importo = it }, label = { Text("Importo in euro") }, singleLine = true)
                        Button(enabled = !inCorso, onClick = {
                            esegui {
                                viewModel.registraPagamento(utente, scelto, prezzoInCentesimi(importo) ?: 0)
                                importo = ""
                                aggiornamento++
                                messaggio = "Pagamento registrato"
                            }
                        }) { Text("Registra pagamento") }
                    }
                }
                if (messaggio.isNotBlank()) Text(messaggio)
            }
        },
        confirmButton = { TextButton(onClick = onClose, enabled = !inCorso) { Text("Chiudi") } }
    )
}

private fun euro(centesimi: Long) = "${centesimi / 100},${(centesimi % 100).toString().padStart(2, '0')} €"
