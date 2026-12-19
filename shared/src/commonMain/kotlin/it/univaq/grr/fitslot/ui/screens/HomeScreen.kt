package it.univaq.grr.fitslot.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.ui.components.EqualHeightGrid
import it.univaq.grr.fitslot.ui.navigator.AppDestination
import it.univaq.grr.fitslot.ui.navigator.AppDestinations
import it.univaq.grr.fitslot.ui.navigator.NavSurface
import it.univaq.grr.fitslot.ui.navigator.Screens
import it.univaq.grr.fitslot.ui.navigator.titleFor

@Composable
fun HomeScreen(
    navController: NavController,
    user: User?,
    wide: Boolean,
    testing: Boolean = false,
) {
    val maxColumns = if (wide) 3 else 1
    val destinations = AppDestinations.visibleFor(user, NavSurface.HOME, testing)

    fun open(screen: Screens) {
        navController.navigate(screen) { launchSingleTop = true }
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 1000.dp).fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            val title = when (user?.ruolo) {
                Ruolo.RECEPIONIST -> "Home reception"
                null -> "Benvenuto in FitSlot"
                else -> "Home ${user.ruolo.value.lowercase()}"
            }
            Text(title, style = MaterialTheme.typography.headlineMedium)

            when {
                destinations.isEmpty() -> {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 64.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Icon(Icons.Default.FitnessCenter, null, Modifier.size(48.dp), MaterialTheme.colorScheme.primary)
                        Text("Nessuna attività disponibile per il tuo profilo.")
                    }
                }
                user?.ruolo == Ruolo.GESTORE -> {
                    val groups = destinations.groupBy { it.group }.entries.toList()
                    EqualHeightGrid(groups, minColumnWidth = 222.dp, maxColumns = maxColumns) { (group, items) ->
                        HomeGroup(group, items, user) { open(it) }
                    }
                }
                else -> {
                    EqualHeightGrid(destinations, minColumnWidth = 222.dp, maxColumns = maxColumns) { destination ->
                        HomeShortcutCard(destination, user) { open(destination.screen) }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeGroup(
    group: String?,
    items: List<AppDestination>,
    user: User,
    onOpen: (Screens) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        if (group != null) {
            Text(
                group,
                modifier = Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        items.forEachIndexed { index, destination ->
            if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            Row(
                Modifier.fillMaxWidth().clickable { onOpen(destination.screen) }.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(destination.icon, null)
                Text(destination.titleFor(user), Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun HomeShortcutCard(
    destination: AppDestination,
    user: User?,
    onClick: () -> Unit,
) {
    val primary = destination == AppDestinations.LogAccesso ||
        destination == AppDestinations.CertificatoMedico || destination == AppDestinations.Login
    val title = if (destination == AppDestinations.LogAccesso) "Registra ingresso" else destination.titleFor(user)
    val color = if (destination == AppDestinations.LogAccesso) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = color),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(destination.icon, null, Modifier.size(32.dp), MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(
                    destination.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val action = destination.action ?: title
            if (primary) {
                Button(onClick, Modifier.fillMaxWidth().padding(top = 16.dp)) { Text(action) }
            } else {
                OutlinedButton(onClick, Modifier.fillMaxWidth().padding(top = 16.dp)) { Text(action) }
            }
        }
    }
}
