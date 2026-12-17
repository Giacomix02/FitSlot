package it.univaq.grr.fitslot.ui.navigator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import it.univaq.grr.fitslot.data.local.AppDatabase
import it.univaq.grr.fitslot.data.repository.CertificatoMedicoRepositoryImpl
import it.univaq.grr.fitslot.domain.models.User
import it.univaq.grr.fitslot.data.repository.CatalogoRepositoryImpl
import it.univaq.grr.fitslot.data.repository.SalaRepositoryImpl
import it.univaq.grr.fitslot.data.repository.UserRepositoryImpl
import it.univaq.grr.fitslot.ui.screens.CorsiScreen.CorsiScreen
import it.univaq.grr.fitslot.ui.screens.FasceOrarieScreen.FasceOrarieScreen
import it.univaq.grr.fitslot.ui.screens.HomeScreen
import it.univaq.grr.fitslot.ui.screens.LogIngresso.LogAccessoScreen
import it.univaq.grr.fitslot.ui.screens.LoginScreen.LoginScreen
import it.univaq.grr.fitslot.ui.screens.ModificaProfiloIscritto.ModificaProfiloIscrittoScreen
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
    navController: NavHostController = rememberNavController(),
) {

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

    fun logout() {
        GestioneUserLocalStorage.logout()
        // quando torno alla home cancello anche tutto lo stack della navigazione
        navController.navigate(Screens.Home) { popUpTo(0) { inclusive = true } }
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawerContent(
                user = user,
                navController = navController,
                testing = testing,
                onClose = { scope.launch { drawerState.close() } },
                onLogout = { logout() },
            )
        },
    ) {
        Scaffold(
            topBar = {
                AppTopBar(
                    user = user,
                    currentScreen = currentScreen,
                    testing = testing,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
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

                composable<Screens.ModificaProfiloIscritto> {
                    GuardedDestination(AppDestinations.ModificaProfilo, user, testing, navController) {
                        ModificaProfiloIscrittoScreen(navController)
                    }
                }

                composable<Screens.CertificatoMedico> {
                    GuardedDestination(AppDestinations.CertificatoMedico, user, testing, navController) {
                        CertificatoMedicoScreen(navController)
                    }
                }

                composable<Screens.CertificatiReception> {
                    GuardedDestination(AppDestinations.CertificatiReception, user, testing, navController) {
                        val db = remember { AppDatabase.create() }
                        val repository = remember(db) {
                            CertificatoMedicoRepositoryImpl(db.certificatoMedicoDao(), db.userDao())
                        }
                        val vm = viewModel {
                            CertificatiReceptionViewModel(repository, UserRepositoryImpl(db.userDao()))
                        }
                        CertificatiReceptionScreen(vm, repository) { navController.popBackStack() }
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
                        val salaRepository = remember { SalaRepositoryImpl(AppDatabase.create().salaDao()) }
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
                        DestinazioneCatalogo(TipoCatalogo.ABBONAMENTI, conSale = true) {
                            navController.popBackStack()
                        }
                    }
                }

                composable<Screens.PianiAPunti> {
                    GuardedDestination(AppDestinations.PianiAPunti, user, testing, navController) {
                        DestinazioneCatalogo(TipoCatalogo.PIANI_A_PUNTI) {
                            navController.popBackStack()
                        }
                    }
                }
            }
        }
    }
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
private fun DestinazioneCatalogo(tipo: TipoCatalogo, conSale: Boolean = false, onIndietro: () -> Unit) {
    val database = remember { AppDatabase.create() }
    val catalogoRepository = remember(database) { CatalogoRepositoryImpl(database.catalogoDao()) }
    val salaRepository = remember(database, conSale) {
        if (conSale) SalaRepositoryImpl(database.salaDao()) else null
    }
    val vm = viewModel(key = tipo.name) { CatalogoViewModel(tipo, catalogoRepository) }
    val stato by vm.uiState.collectAsStateWithLifecycle()
    val saleVm = if (salaRepository != null) viewModel { AssociazioneSaleViewModel(catalogoRepository, salaRepository) } else null
    val corsiVm = if (salaRepository != null) viewModel { AssociazioneCorsiViewModel(catalogoRepository) } else null
    CatalogoScreen(
        tipo, stato, vm::aggiornaNome, vm::aggiornaPrezzo, vm::aggiornaQuantita,
        vm::salva, vm::nuovo, vm::modifica, vm::richiediEliminazione,
        vm::confermaEliminazione, vm::annullaEliminazione, onIndietro, saleVm, corsiVm
    )
}
