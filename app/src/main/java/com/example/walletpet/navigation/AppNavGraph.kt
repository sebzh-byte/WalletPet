package com.example.walletpet.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.walletpet.core.ui.components.BarraInferior
import com.example.walletpet.core.ui.theme.Crema
import com.example.walletpet.core.ui.theme.FuenteTexto
import com.example.walletpet.presentation.auth.view.AuthGate
import com.example.walletpet.presentation.gastos.view.GastosScreen
import com.example.walletpet.presentation.gastos.view.ReporteDetalleScreen
import com.example.walletpet.presentation.gastos.view.ReportesScreen
import com.example.walletpet.presentation.inicio.view.HomeScreen
import com.example.walletpet.presentation.login.view.LoginScreen
import com.example.walletpet.presentation.login.viewmodel.SesionViewModel
import com.example.walletpet.presentation.metas.view.MetasScreen
import com.example.walletpet.presentation.splash.view.SplashScreen
import com.example.walletpet.presentation.tienda.view.TiendaScreen

/**
 * Punto de entrada de la interfaz:
 * splash → (sin sesión) login → app
 * splash → (con sesión guardada) huella/PIN → app
 */
@Composable
fun WalletPetApp(sesionViewModel: SesionViewModel = viewModel(factory = SesionViewModel.Factory)) {
    val usuario by sesionViewModel.usuarioActual.collectAsStateWithLifecycle()
    var mostrandoSplash by rememberSaveable { mutableStateOf(true) }
    // La huella solo se pide si al abrir la app ya había una sesión guardada
    var pedirHuella by rememberSaveable { mutableStateOf(false) }

    // La letra de todo el texto de la app (los títulos usan otra, ver Fuentes.kt)
    ProvideTextStyle(TextStyle(fontFamily = FuenteTexto)) {
        val actual = usuario
        when {
            mostrandoSplash -> SplashScreen {
                pedirHuella = sesionViewModel.usuarioActual.value != null
                mostrandoSplash = false
            }
            actual == null -> LoginScreen()
            pedirHuella -> AuthGate { AppNavGraph(actual, sesionViewModel::cerrarSesion) }
            else -> AppNavGraph(actual, sesionViewModel::cerrarSesion)
        }
    }
}

@Composable
fun AppNavGraph(usuario: String, onCerrarSesion: () -> Unit) {
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val pestana = Routes.pestanaDe(entrada?.destination?.route)

    Box(Modifier.fillMaxSize().background(Crema)) {
        NavHost(
            navController = nav,
            startDestination = Routes.INICIO,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Routes.INICIO) {
                HomeScreen(
                    usuario = usuario,
                    onCerrarSesion = onCerrarSesion,
                    onIrATienda = { nav.irAPestana(Routes.TIENDA) },
                    onIrAMetas = { nav.irAPestana(Routes.METAS) }
                )
            }
            composable(Routes.TIENDA) { TiendaScreen() }
            composable(Routes.METAS) { MetasScreen() }
            composable(Routes.GASTOS) {
                GastosScreen(onVerReportes = { nav.navigate(Routes.REPORTES) })
            }
            composable(Routes.REPORTES) {
                ReportesScreen(
                    onAbrir = { clave -> nav.navigate(Routes.reporte(clave)) },
                    onVolver = { nav.popBackStack() }
                )
            }
            composable(
                Routes.REPORTE_DETALLE,
                arguments = listOf(navArgument("clave") { type = NavType.StringType })
            ) { entry ->
                ReporteDetalleScreen(
                    clave = entry.arguments?.getString("clave").orEmpty(),
                    onVolver = { nav.popBackStack() }
                )
            }
        }

        BarraInferior(
            seleccion = pestana,
            onSelect = { nav.irAPestana(Routes.pestanas[it]) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

/** Cambia de pestaña sin apilar pantallas repetidas (el botón atrás regresa a Inicio). */
private fun NavController.irAPestana(ruta: String) {
    navigate(ruta) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
