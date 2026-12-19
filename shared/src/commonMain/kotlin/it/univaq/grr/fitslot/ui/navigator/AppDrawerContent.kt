package it.univaq.grr.fitslot.ui.navigator

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.univaq.grr.fitslot.domain.models.Ruolo
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.ui.components.NavigationDrawerItem

@Composable
fun AppDrawerContent(
    user: User?,
    currentScreen: Screens?,
    testing: Boolean,
    onClose: (() -> Unit)?,
    onNavigate: (Screens) -> Unit,
    onLogout: () -> Unit,
) {
    val destinations = AppDestinations.visibleFor(user, NavSurface.DRAWER, testing)
    val groups = destinations.groupBy { if (user?.ruolo == Ruolo.GESTORE) it.group else null }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(vertical = 12.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) { FitSlotBrand() }
                if (onClose != null) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Chiudi il menù")
                    }
                }
            }

            if (user != null) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RoleAvatar(user.ruolo)
                    Spacer(Modifier.width(10.dp))
                    Text(user.ruolo.value, style = MaterialTheme.typography.titleSmall)
                }
            }

            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                groups.forEach { (group, items) ->
                    if (group != null) {
                        Text(
                            group,
                            modifier = Modifier.padding(start = 16.dp, top = 6.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items.forEach { destination ->
                        NavigationDrawerItem(
                            label = destination.titleFor(user),
                            icon = destination.icon,
                            selected = currentScreen == destination.screen,
                            onClick = { onNavigate(destination.screen) },
                        )
                    }
                }
            }

            if (user != null) {
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                NavigationDrawerItem(
                    label = "Esci",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    onClick = onLogout,
                )
            }
        }
    }
}

@Composable
fun FitSlotBrand() {
    val color = MaterialTheme.colorScheme.primary
    Row(Modifier.height(48.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(24.dp)) {
            drawLine(color, Offset(size.width * 0.44f, 4.dp.toPx()), Offset(4.dp.toPx(), 17.dp.toPx()), 5.dp.toPx())
            drawLine(color, Offset(size.width * 0.84f, 7.dp.toPx()), Offset(13.dp.toPx(), 20.dp.toPx()), 5.dp.toPx())
        }
        Spacer(Modifier.width(6.dp))
        Text("FitSlot", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RoleAvatar(role: Ruolo, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(34.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(role.value.take(1), style = MaterialTheme.typography.labelLarge)
        }
    }
}

internal fun AppDestination.titleFor(user: User?): String =
    if (screen == Screens.Registration && user?.ruolo == Ruolo.GESTORE) "Registra utente" else label
