package it.univaq.grr.fitslot.ui.navigator

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.ui.components.NavigationDrawerItem

@Composable
fun AppDrawerContent(
    user: User?,
    navController: NavController,
    testing: Boolean,
    onClose: () -> Unit,
    onLogout: () -> Unit,
) {
    ModalDrawerSheet {
        fun navigate(screen: Screens) {
            navController.navigate(screen) { launchSingleTop = true }
            onClose()
        }

        // Header
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.large,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Utente",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(28.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = user?.let { "${it.nome} ${it.cognome}" } ?: "Ospite",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = user?.ruolo?.value ?: "Non autenticato",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    )
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            // Il drawer sostituisce la top bar quando la finestra è troppo
            // stretta: mostra quindi le stesse destinazioni (inclusa Home).
            AppDestinations.visibleFor(user, NavSurface.TOP_BAR, testing).forEach { destination ->
                NavigationDrawerItem(
                    label = destination.label,
                    icon = destination.icon,
                    onClick = { navigate(destination.screen) },
                )
            }

            if (user != null) {
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                NavigationDrawerItem(
                    label = "Logout",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    onClick = onLogout,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
