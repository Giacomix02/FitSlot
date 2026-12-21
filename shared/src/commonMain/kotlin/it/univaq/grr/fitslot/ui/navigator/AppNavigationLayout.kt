package it.univaq.grr.fitslot.ui.navigator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import it.univaq.grr.fitslot.Screens
import it.univaq.grr.fitslot.domain.models.User
import kotlinx.coroutines.launch

@Composable
fun AppNavigationLayout(
    user: User?,
    isSelected: (Screens) -> Boolean,
    testing: Boolean,
    onNavigate: (Screens) -> Unit,
    onLogout: () -> Unit,
    fab: (@Composable () -> Unit)?,
    content: @Composable (PaddingValues, Boolean) -> Unit,
) {
    val scope = rememberCoroutineScope()

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // La stessa UI si adatta alla larghezza della finestra.
        val wide = maxWidth >= 760.dp
        val drawerWidth = if (maxWidth < 424.dp) maxWidth * 0.85f else 360.dp

        // Quando cambia il layout, il menu riparte chiuso.
        val drawerState = key(wide) { rememberDrawerState(DrawerValue.Closed) }

        fun closeMenu() {
            if (!wide) scope.launch { drawerState.close() }
        }

        val menu: @Composable ((() -> Unit)?) -> Unit = { onClose ->
            AppDrawerContent(
                user = user,
                isSelected = isSelected,
                testing = testing,
                onClose = onClose,
                onNavigate = { screen ->
                    onNavigate(screen)
                    closeMenu()
                },
                onLogout = {
                    onLogout()
                    closeMenu()
                },
            )
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = !wide,
            drawerContent = {
                if (!wide) {
                    ModalDrawerSheet(drawerState, modifier = Modifier.width(drawerWidth)) {
                        menu(::closeMenu)
                    }
                }
            },
        ) {
            Row(Modifier.fillMaxSize()) {
                if (wide) {
                    Box(Modifier.width(232.dp).fillMaxHeight()) {
                        menu(null)
                    }
                    Box(
                        Modifier.width(1.dp).fillMaxHeight()
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    topBar = {
                        if (!wide) {
                            TopAppBar(
                                title = { FitSlotBrand() },
                                navigationIcon = {
                                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                        Icon(Icons.Default.Menu, contentDescription = "Apri il menù")
                                    }
                                },
                                actions = {
                                    if (user != null) {
                                        IconButton(
                                            onClick = { scope.launch { drawerState.open() } },
                                            modifier = Modifier.semantics { contentDescription = "Menu account" },
                                        ) {
                                            RoleAvatar(user.ruolo)
                                        }
                                    }
                                },
                            )
                        }
                    },
                    floatingActionButton = { fab?.invoke() },
                    content = { padding -> content(padding, wide) },
                )
            }
        }
    }
}
