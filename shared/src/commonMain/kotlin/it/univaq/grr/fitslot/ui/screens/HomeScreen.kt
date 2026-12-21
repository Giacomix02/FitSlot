package it.univaq.grr.fitslot.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.ui.navigator.AppDestination
import it.univaq.grr.fitslot.ui.navigator.AppDestinations
import it.univaq.grr.fitslot.Screens

@Composable
fun HomeScreen(
    navController: NavController,
    user: User?,
    wide: Boolean,
) {
    val destinations = AppDestinations.perRuolo(user?.ruolo)

    fun open(screen: Screens) {
        navController.navigate(screen) { launchSingleTop = true }
    }

    BoxWithConstraints(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        val contentWidth = if (maxWidth > 1000.dp) 1000.dp else maxWidth
        val columns = when {
            !wide -> 1
            contentWidth >= 738.dp -> 3
            contentWidth >= 500.dp -> 2
            else -> 1
        }

        Column(
            Modifier.width(contentWidth).verticalScroll(rememberScrollState()).padding(20.dp),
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
                    HomeRows(AppDestinations.gruppiGestore, columns) { group ->
                        HomeGroup(group, destinations.filter { it.group == group }) { open(it) }
                    }
                }
                else -> {
                    HomeRows(destinations, columns) { destination ->
                        HomeShortcutCard(destination, wide) { open(destination.screen) }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> HomeRows(items: List<T>, columns: Int, content: @Composable (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { item ->
                    Box(Modifier.weight(1f)) { content(item) }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun HomeGroup(
    group: String,
    items: List<AppDestination>,
    onOpen: (Screens) -> Unit,
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Text(
            group,
            modifier = Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        items.forEach { destination ->
            if (destination != items.first()) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            Row(
                Modifier.fillMaxWidth().clickable { onOpen(destination.screen) }.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(destination.icon, null)
                Text(destination.label, Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun HomeShortcutCard(
    destination: AppDestination,
    wide: Boolean,
    onClick: () -> Unit,
) {
    val primary = destination == AppDestinations.accesso ||
        destination == AppDestinations.certificato || destination == AppDestinations.login
    val title = if (destination == AppDestinations.accesso) "Registra ingresso" else destination.label
    val color = if (destination == AppDestinations.accesso) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color),
    ) {
        Column(
            Modifier.fillMaxWidth().heightIn(min = if (wide) 200.dp else 0.dp).padding(20.dp),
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
