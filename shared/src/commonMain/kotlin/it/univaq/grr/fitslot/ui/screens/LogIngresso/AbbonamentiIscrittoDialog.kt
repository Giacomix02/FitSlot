package it.univaq.grr.fitslot.ui.screens.LogIngresso

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.local.dao.*
import it.univaq.grr.fitslot.ui.components.DropDownSelector
import it.univaq.grr.fitslot.utils.prezzoInCentesimi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun AbbonamentiIscrittoDialog(
    utente: Long,
    onClose: () -> Unit,
    certificatoValido: Boolean = false,
    dao: ReceptionDao = AppDatabase.create().receptionDao()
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
    var risultato by remember { mutableStateOf("") }
    var inCorso by remember { mutableStateOf(false) }
    var assegna by remember { mutableStateOf(false) }
    var aggiornamento by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val scelto = iscrizione

    LaunchedEffect(utente, aggiornamento) {
        piani = dao.piani()
        iscrizioni = dao.iscrizioni(utente)
        servizi = dao.servizi()
    }
    val inclusi by produceState(emptyList<CostoServizio>(), scelto, servizi) {
        value = if (scelto?.aIngressi == true) {
            dao.costi(utente, scelto.id).mapNotNull { costoSalvato ->
                servizi.firstOrNull { it.id == costoSalvato.servizioId && it.corso == costoSalvato.corso }
                    ?.let { CostoServizio(it, costoSalvato.costoIngressi) }
            }
        } else emptyList()
    }
    LaunchedEffect(utente, scelto, aggiornamento) {
        pagato = if (scelto == null) 0 else dao.totalePagato(utente, scelto.id, scelto.aIngressi)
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
                            dao.assegna(utente, daAssegnare, costi.map { CostoServizio(it.key, it.value.toInt()) },
                                System.currentTimeMillis())
                            aggiornamento++
                            iscrizione = dao.iscrizioni(utente).first {
                                it.id == daAssegnare.id && it.aIngressi == daAssegnare.aIngressi
                            }
                            servizio = null
                            assegna = false
                            messaggio = "Piano assegnato"
                        }
                    }) { Text("Conferma assegnazione") }
                } else {
                    if (iscrizioni.none { it.aIngressi }) Text("Nessun abbonamento a ingressi")
                    DropDownSelector(iscrizioni, scelto, { iscrizione = it; servizio = null; risultato = ""; importo = "" },
                        "Abbonamento assegnato", itemLabel = { it.nome })
                    if (scelto != null) {
                        if (scelto.aIngressi) {
                            Text(scelto.residui?.let { "Ingressi residui: $it" } ?: "Saldo ingressi non disponibile")
                            inclusi.forEach { Text("${it.servizio.etichetta()} · ${it.costo} ingressi") }
                        }
                        DropDownSelector(servizi, servizio, { servizio = it; risultato = "" },
                            "Servizio", itemLabel = { it.etichetta() })
                        val daVerificare = servizio
                        val costoSelezionato = inclusi.firstOrNull { it.servizio == daVerificare }?.costo
                        if (costoSelezionato != null && scelto.residui != null) {
                            Text(if (scelto.residui >= costoSelezionato) "Saldo sufficiente" else "Saldo insufficiente")
                        }
                        Button(enabled = daVerificare != null && !inCorso, onClick = {
                            if (daVerificare != null) esegui {
                                risultato = dao.verificaAccesso(utente, scelto, daVerificare, System.currentTimeMillis())
                            }
                        }) { Text("Verifica accesso") }
                        if (risultato.isNotBlank()) Text(risultato)
                        if (risultato == "Accesso consentito" && daVerificare != null) {
                            if (!certificatoValido) Text("Per registrare l’accesso serve un certificato valido")
                            Button(enabled = certificatoValido && !inCorso, onClick = {
                                esegui {
                                    dao.registraAccesso(utente, scelto, daVerificare, System.currentTimeMillis())
                                    iscrizione = dao.iscrizioni(utente).first {
                                        it.id == scelto.id && it.aIngressi == scelto.aIngressi
                                    }
                                    aggiornamento++
                                    risultato = ""
                                    messaggio = "Accesso registrato"
                                }
                            }) { Text("Registra accesso al servizio") }
                        }
                        Text("Pagato: ${euro(pagato)} · Da pagare: ${euro(scelto.prezzo - pagato)}")
                        OutlinedTextField(importo, { importo = it }, label = { Text("Importo in euro") }, singleLine = true)
                        Button(enabled = !inCorso, onClick = {
                            esegui {
                                dao.registraPagamento(utente, scelto, prezzoInCentesimi(importo) ?: 0, System.currentTimeMillis())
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

private fun ServizioReception.etichetta() = "${if (corso) "Corso" else "Sala"}: $nome"
private fun euro(centesimi: Long) = "${centesimi / 100},${(centesimi % 100).toString().padStart(2, '0')} €"
