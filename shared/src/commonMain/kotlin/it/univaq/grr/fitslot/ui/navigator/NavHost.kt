package it.univaq.grr.fitslot.ui.navigator

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.repository.CertificatoMedicoRepositoryImpl
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.domain.repository.CatalogoRepository
import it.univaq.grr.fitslot.domain.repository.SalaRepository
import it.univaq.grr.fitslot.ui.screens.CorsiScreen.CorsiScreen
import it.univaq.grr.fitslot.ui.screens.FasceOrarieScreen.FasceOrarieScreen
import it.univaq.grr.fitslot.ui.screens.HomeScreen
import it.univaq.grr.fitslot.ui.screens.LogIngresso.LogAccessoScreen
import it.univaq.grr.fitslot.ui.screens.LoginScreen.LoginScreen
import it.univaq.grr.fitslot.ui.screens.RegistrationScreen.RegistrationScreen
import it.univaq.grr.fitslot.ui.screens.UploadCertificatoMedico.UploadCertificatoMedicoScreen
import it.univaq.grr.fitslot.ui.screens.associazioneCorsi.AssociazioneCorsiViewModel
import it.univaq.grr.fitslot.ui.screens.associazioneSale.AssociazioneSaleViewModel
import it.univaq.grr.fitslot.ui.screens.catalogo.CatalogoScreen
import it.univaq.grr.fitslot.ui.screens.catalogo.CatalogoViewModel
import it.univaq.grr.fitslot.ui.screens.catalogo.TipoCatalogo
import it.univaq.grr.fitslot.ui.screens.certificatiReception.CertificatiReceptionScreen
import it.univaq.grr.fitslot.ui.screens.certificatiReception.CertificatiReceptionViewModel
import it.univaq.grr.fitslot.ui.screens.certificatoMedico.CertificatoMedicoScreen
import it.univaq.grr.fitslot.ui.screens.creazioneSala.CreazioneSalaScreen
import it.univaq.grr.fitslot.ui.screens.creazioneSala.CreazioneSalaViewModel
import it.univaq.grr.fitslot.utils.EnvRetriever
import it.univaq.grr.fitslot.utils.GestioneUserLocalStorage
import kotlinx.coroutines.launch

@Composable
fun Navigation(
    salaRepository: SalaRepository,
    catalogoRepository: CatalogoRepository,
) {
    val navController = rememberNavController()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // FAB hoistato: ogni schermata può registrare il proprio FAB tramite fab setter
    var fab by remember { mutableStateOf<(@Composable () -> Unit)?>(null) }

    // Reset FAB ad ogni cambio di destinazione (evita race condition tra dispose/compose)
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(currentBackStackEntry) {
        fab = null
    }

    // LocalStorage usa una mutableStateMapOf: questa lettura è già osservabile.
    val user = GestioneUserLocalStorage.getCurrentUser()
    val testing = EnvRetriever.get("TESTING") == "true"

    val currentScreen = currentBackStackEntry?.destination?.let { destination ->
        AppDestinations.all.firstOrNull { destination.hasRoute(it.screen::class) }?.screen
    }

    fun navigateTo(screen: Screens) {
        navController.navigate(screen) { launchSingleTop = true }
    }

    fun openDrawer() {
        scope.launch { drawerState.open() }
    }

    fun closeDrawer() {
        scope.launch { drawerState.close() }
    }

    fun logout() {
        GestioneUserLocalStorage.logout()
        // quando torno alla home cancello anche tutto lo stack della navigazione
        navController.navigate(Screens.Home) { popUpTo(0) { inclusive = true } }
        closeDrawer()
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val topBarDestinations = AppDestinations.visibleFor(user, NavSurface.TOP_BAR, testing)
        val useDrawerNavigation = !rememberTopBarFits(
            availableWidth = maxWidth,
            destinations = topBarDestinations,
            user = user,
        )
        val density = LocalDensity.current
        val drawerWidthPx = with(density) {
            minOf(DrawerDefaults.MaximumDrawerWidth, maxWidth).toPx()
        }
        val scrimColor = DrawerDefaults.scrimColor

        // A ogni cambio di modalità il drawer deve ripartire chiuso: in
        // particolare, passando alla modalità stretta compare l'hamburger ma
        // il menu laterale resta chiuso finché l'utente non lo apre.
        LaunchedEffect(useDrawerNavigation) {
            drawerState.snapTo(DrawerValue.Closed)
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = useDrawerNavigation,
            scrimColor = Color.Unspecified,
            drawerContent = {
                if (useDrawerNavigation) {
                    AppDrawerContent(
                        user = user,
                        navController = navController,
                        testing = testing,
                        onClose = { closeDrawer() },
                        onLogout = { logout() },
                    )
                }
            },
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(Modifier.fillMaxSize()) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        AppTopBar(
                            user = user,
                            currentScreen = currentScreen,
                            testing = testing,
                            useDrawerNavigation = useDrawerNavigation,
                            onOpenDrawer = {
                                if (useDrawerNavigation) {
                                    openDrawer()
                                }
                            },
                            onNavigate = { navigateTo(it) },
                            onLogout = { logout() },
                        )
                    },
                    floatingActionButton = { fab?.invoke() },
                ) { padding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screens.Home,
                        modifier = Modifier.padding(padding),
                    ) {
                        composable<Screens.Home> {
                            HomeScreen(navController, user, testing)
                        }

                        composable<Screens.Login> {
                            GuardedDestination(AppDestinations.Login, user, testing, navController) {
                                LoginScreen(navController)
                            }
                        }

                        composable<Screens.Registration> {
                            GuardedDestination(AppDestinations.Registrazione, user, testing, navController) {
                                RegistrationScreen(navController)
                            }
                        }

                        composable<Screens.CertificatoMedico> {
                            GuardedDestination(AppDestinations.CertificatoMedico, user, testing, navController) {
                                CertificatoMedicoScreen(navController)
                            }
                        }

                        composable<Screens.CertificatiReception> {
                            GuardedDestination(AppDestinations.CertificatiReception, user, testing, navController) {
                                val vm = viewModel {
                                    val db = AppDatabase.create()
                                    CertificatiReceptionViewModel(CertificatoMedicoRepositoryImpl(db.certificatoMedicoDao()))
                                }
                                CertificatiReceptionScreen(
                                    vm,
                                    CertificatoMedicoRepositoryImpl(AppDatabase.create().certificatoMedicoDao()),
                                ) { navController.popBackStack() }
                            }
                        }

                        composable<Screens.CorsiScreen> {
                            GuardedDestination(AppDestinations.Corsi, user, testing, navController) {
                                CorsiScreen(onFabChange = { fab = it })
                            }
                        }

                        composable<Screens.FasceOrarieScreen> {
                            GuardedDestination(AppDestinations.FasceOrarie, user, testing, navController) {
                                FasceOrarieScreen(onFabChange = { fab = it })
                            }
                        }

                        composable<Screens.LogAccesso> {
                            GuardedDestination(AppDestinations.LogAccesso, user, testing, navController) {
                                LogAccessoScreen(navController)
                            }
                        }

                        composable<Screens.UploadCertificatoMedicoScreen> {
                            GuardedDestination(AppDestinations.UploadCertificato, user, testing, navController) {
                                UploadCertificatoMedicoScreen(navController)
                            }
                        }

                        composable<Screens.CreazioneSala> {
                            GuardedDestination(AppDestinations.CreazioneSala, user, testing, navController) {
                                val vm = viewModel { CreazioneSalaViewModel(salaRepository) }
                                val stato by vm.uiState.collectAsStateWithLifecycle()
                                Column(Modifier.fillMaxSize()) {
                                    TextButton(
                                        onClick = { navController.popBackStack() },
                                        enabled = !stato.salvataggioInCorso,
                                    ) {
                                        Text("Torna alla Home")
                                    }
                                    CreazioneSalaScreen(
                                        stato, vm::aggiornaNome, vm::aggiornaCapienza, vm::salva,
                                        vm::modifica, vm::annullaModifica, vm::richiediEliminazione,
                                        vm::confermaEliminazione, vm::annullaEliminazione,
                                    )
                                }
                            }
                        }

                        composable<Screens.Abbonamenti> {
                            GuardedDestination(AppDestinations.Abbonamenti, user, testing, navController) {
                                DestinazioneCatalogo(TipoCatalogo.ABBONAMENTI, catalogoRepository, salaRepository) {
                                    navController.popBackStack()
                                }
                            }
                        }

                        composable<Screens.PianiAPunti> {
                            GuardedDestination(AppDestinations.PianiAPunti, user, testing, navController) {
                                DestinazioneCatalogo(TipoCatalogo.PIANI_A_PUNTI, catalogoRepository) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    }
                }
                if (useDrawerNavigation) {
                    DrawerScrimOverlay(
                        drawerState = drawerState,
                        drawerWidthPx = drawerWidthPx,
                        scrimColor = scrimColor,
                        onDismiss = { closeDrawer() },
                    )
                }
            }
        }
    }
}

/**
 * Scrim cliccabile del drawer: resta attivo già durante l'animazione di
 * apertura (diversamente dallo scrim interno di ModalNavigationDrawer, che
 * abilita il click solo a drawer completamente aperto).
 */
@Composable
private fun DrawerScrimOverlay(
    drawerState: DrawerState,
    drawerWidthPx: Float,
    scrimColor: Color,
    onDismiss: () -> Unit,
) {
    val visible = drawerState.isOpen || drawerState.targetValue == DrawerValue.Open
    if (!visible) return

    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val offset = drawerState.currentOffset
                val fraction = if (offset.isNaN() || drawerWidthPx <= 0f) {
                    if (drawerState.targetValue == DrawerValue.Open) 1f else 0f
                } else {
                    ((offset + drawerWidthPx) / drawerWidthPx).coerceIn(0f, 1f)
                }
                drawRect(
                    color = scrimColor.copy(alpha = scrimColor.alpha * fraction),
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onDismiss,
            ),
    )
}

/**
 * Applica la policy dichiarata nel registro [AppDestinations] a una rotta.
 * Aggiungere una pagina al registro significa proteggerla automaticamente.
 */
@Composable
private fun GuardedDestination(
    destination: AppDestination,
    user: User?,
    testing: Boolean,
    navController: NavController,
    content: @Composable () -> Unit,
) {
    if (destination.access.allows(user, testing)) {
        content()
    } else {
        AccessoNegato(destination, user, navController)
    }
}

@Composable
private fun AccessoNegato(
    destination: AppDestination,
    user: User?,
    navController: NavController,
) {
    val ruoli = destination.access.roles.joinToString { it.value }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Accesso riservato", style = MaterialTheme.typography.headlineSmall)
        Text(destination.label, style = MaterialTheme.typography.titleMedium)
        Text(
            text = if (ruoli.isEmpty()) {
                "Questa pagina non è disponibile per il tuo profilo."
            } else {
                "Questa pagina è disponibile per: $ruoli"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (user == null) {
            TextButton(
                onClick = { navController.navigate(Screens.Login) { launchSingleTop = true } },
            ) {
                Text("Accedi")
            }
        }
        TextButton(
            onClick = { navController.navigate(Screens.Home) { launchSingleTop = true } },
        ) {
            Text("Torna alla Home")
        }
    }
}

@Composable
private fun DestinazioneCatalogo(
    tipo: TipoCatalogo,
    repository: CatalogoRepository,
    saleRepository: SalaRepository? = null,
    onIndietro: () -> Unit,
) {
    val vm = viewModel(key = tipo.name) { CatalogoViewModel(tipo, repository) }
    val stato by vm.uiState.collectAsStateWithLifecycle()
    val saleVm = if (saleRepository != null) viewModel { AssociazioneSaleViewModel(repository, saleRepository) } else null
    val corsiVm = if (saleRepository != null) viewModel { AssociazioneCorsiViewModel(repository) } else null
    CatalogoScreen(
        tipo, stato, vm::aggiornaNome, vm::aggiornaPrezzo, vm::aggiornaQuantita,
        vm::salva, vm::nuovo, vm::modifica, vm::richiediEliminazione,
        vm::confermaEliminazione, vm::annullaEliminazione, onIndietro, saleVm, corsiVm,
    )
}
