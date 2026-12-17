package it.univaq.grr.fitslot.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.ui.components.EqualHeightGrid
import it.univaq.grr.fitslot.ui.navigator.AppDestination
import it.univaq.grr.fitslot.ui.navigator.AppDestinations
import it.univaq.grr.fitslot.ui.navigator.NavSurface

@Composable
fun HomeScreen(
    navController: NavController,
    user: User?,
    testing: Boolean = false,
) {
    val destinations = AppDestinations.visibleFor(user, NavSurface.HOME, testing)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HomeHeader(user)

            if (destinations.isEmpty()) {
                Text(
                    text = "Non ci sono pagine disponibili per il tuo profilo.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                EqualHeightGrid(
                    items = destinations,
                    minColumnWidth = 260.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) { destination ->
                    HomeShortcutCard(destination) {
                        navController.navigate(destination.screen) { launchSingleTop = true }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(user: User?) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = user?.let { "Ciao, ${it.nome}" } ?: "Benvenuto in FitSlot",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = user?.ruolo?.value ?: "Accedi o registrati per iniziare",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (user != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Attività disponibili",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HomeShortcutCard(
    destination: AppDestination,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
                Text(
                    text = destination.label,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Spacer(Modifier.height(12.dp))
            if (destination.description.isNotEmpty()) {
                Text(
                    text = destination.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
