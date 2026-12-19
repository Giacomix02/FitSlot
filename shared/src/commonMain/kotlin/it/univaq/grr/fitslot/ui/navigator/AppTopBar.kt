package it.univaq.grr.fitslot.ui.navigator

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import it.univaq.grr.fitslot.domain.models.User

/**
 * Dimensioni condivise tra il layout della top bar e il calcolo della sua
 * larghezza naturale, così la misurazione resta allineata al contenuto reale.
 */
private object TopBarDimensions {
    val RowHorizontalPadding = 8.dp
    val RowVerticalPadding = 6.dp
    val ItemHorizontalPadding = 12.dp
    val ItemVerticalPadding = 8.dp
    val ItemIconSize = 18.dp
    val ItemIconSpacing = 6.dp
    val ItemSpacing = 4.dp

    val UserCardStartPadding = 12.dp
    val UserCardEndPadding = 4.dp
    val UserCardVerticalPadding = 4.dp
    val LogoutButtonSize = 48.dp

    // Padding orizzontale della TopAppBar Material3 (lato titolo e lato azioni).
    val WideTopBarChrome = 24.dp
    // Margine di sicurezza per evitare che arrotondamenti o differenze di font
    // rendano una riga "al limite" e quindi tagliata.
    val FitSafetyMargin = 16.dp
}

private data class TopBarRequiredWidths(
    val destinationsPx: Float,
    val topRowPx: Float,
)

private fun calculateTopBarRequiredWidths(
    destinationLabelWidthsPx: List<Float>,
    titleWidthPx: Float,
    userNameWidthPx: Float,
    userRoleWidthPx: Float,
    hasUser: Boolean,
    density: Float,
): TopBarRequiredWidths {
    fun dpToPx(value: Dp): Float = value.value * density

    val destinationsPx = if (destinationLabelWidthsPx.isEmpty()) {
        0f
    } else {
        val itemWidths = destinationLabelWidthsPx.map { labelWidthPx ->
            dpToPx(
                TopBarDimensions.ItemHorizontalPadding * 2 +
                    TopBarDimensions.ItemIconSize +
                    TopBarDimensions.ItemIconSpacing,
            ) + labelWidthPx
        }
        itemWidths.sum() +
            dpToPx(TopBarDimensions.ItemSpacing) * (itemWidths.size - 1) +
            dpToPx(TopBarDimensions.RowHorizontalPadding * 2) +
            dpToPx(TopBarDimensions.FitSafetyMargin)
    }

    val userCardWidthPx = if (hasUser) {
        dpToPx(
            TopBarDimensions.UserCardStartPadding +
                TopBarDimensions.UserCardEndPadding +
                TopBarDimensions.LogoutButtonSize,
        ) + maxOf(userNameWidthPx, userRoleWidthPx)
    } else {
        0f
    }

    val topRowPx = titleWidthPx +
        userCardWidthPx +
        dpToPx(TopBarDimensions.WideTopBarChrome + TopBarDimensions.FitSafetyMargin)

    return TopBarRequiredWidths(
        destinationsPx = destinationsPx,
        topRowPx = topRowPx,
    )
}

/**
 * Verifica, misurando il testo reale delle destinazioni visibili e della card
 * utente, se la top bar completa entra nella larghezza disponibile.
 */
@Composable
internal fun rememberTopBarFits(
    availableWidth: Dp,
    destinations: List<AppDestination>,
    user: User?,
): Boolean {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val typography = MaterialTheme.typography

    return remember(availableWidth, destinations, user, density, typography, textMeasurer) {
        val normalLabelStyle = typography.labelLarge
        val boldLabelStyle = typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)

        val destinationLabelWidths = destinations.map { destination ->
            maxOf(
                textMeasurer.measure(AnnotatedString(destination.label), normalLabelStyle).size.width,
                textMeasurer.measure(AnnotatedString(destination.label), boldLabelStyle).size.width,
            ).toFloat()
        }

        val titleWidth = textMeasurer
            .measure(AnnotatedString("FitSlot"), typography.titleLarge)
            .size.width
            .toFloat()

        val userNameWidth = if (user != null) {
            textMeasurer
                .measure(AnnotatedString("${user.nome} ${user.cognome}"), typography.labelLarge)
                .size.width
                .toFloat()
        } else {
            0f
        }
        val userRoleWidth = if (user != null) {
            textMeasurer
                .measure(AnnotatedString(user.ruolo.value), typography.labelSmall)
                .size.width
                .toFloat()
        } else {
            0f
        }

        val required = calculateTopBarRequiredWidths(
            destinationLabelWidthsPx = destinationLabelWidths,
            titleWidthPx = titleWidth,
            userNameWidthPx = userNameWidth,
            userRoleWidthPx = userRoleWidth,
            hasUser = user != null,
            density = density.density,
        )
        val availableWidthPx = with(density) { availableWidth.toPx() }

        availableWidthPx >= required.destinationsPx && availableWidthPx >= required.topRowPx
    }
}

/**
 * Barra superiore dell'applicazione desktop.
 *
 * In modalità larga mostra il menù orizzontale con tutte le pagine consentite
 * all'utente e la card utente con il logout in alto a destra.
 * In modalità stretta mostra solo l'hamburger per aprire la barra laterale:
 * riga delle destinazioni e card utente passano nel drawer.
 */
@Composable
fun AppTopBar(
    user: User?,
    currentScreen: Screens?,
    testing: Boolean,
    useDrawerNavigation: Boolean,
    onOpenDrawer: () -> Unit,
    onNavigate: (Screens) -> Unit,
    onLogout: () -> Unit,
) {
    val destinations = AppDestinations.visibleFor(user, NavSurface.TOP_BAR, testing)

    Column(Modifier.fillMaxWidth()) {
        TopAppBar(
            title = { Text("FitSlot") },
            navigationIcon = {
                if (useDrawerNavigation) {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Apri il menù")
                    }
                }
            },
            actions = {
                if (!useDrawerNavigation && user != null) {
                    TopBarUserCard(user = user, onLogout = onLogout)
                }
            },
        )

        if (!useDrawerNavigation && destinations.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = TopBarDimensions.RowHorizontalPadding,
                            vertical = TopBarDimensions.RowVerticalPadding,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(TopBarDimensions.ItemSpacing),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    destinations.forEach { destination ->
                        TopBarItem(
                            destination = destination,
                            selected = currentScreen == destination.screen,
                            onClick = { onNavigate(destination.screen) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBarUserCard(
    user: User,
    onLogout: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.padding(
                start = TopBarDimensions.UserCardStartPadding,
                end = TopBarDimensions.UserCardEndPadding,
                top = TopBarDimensions.UserCardVerticalPadding,
                bottom = TopBarDimensions.UserCardVerticalPadding,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${user.nome} ${user.cognome}",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = user.ruolo.value,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onLogout) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Logout",
                )
            }
        }
    }
}

@Composable
private fun TopBarItem(
    destination: AppDestination,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        Color.Transparent
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = TopBarDimensions.ItemHorizontalPadding,
                vertical = TopBarDimensions.ItemVerticalPadding,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = destination.icon,
                contentDescription = null,
                modifier = Modifier.size(TopBarDimensions.ItemIconSize),
            )
            Spacer(Modifier.width(TopBarDimensions.ItemIconSpacing))
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}
