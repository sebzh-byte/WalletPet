package com.example.walletpet.presentation.login.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.walletpet.R
import com.example.walletpet.core.common.rememberVersionApp
import com.example.walletpet.core.ui.components.BotonClaro
import com.example.walletpet.core.ui.components.BotonOliva
import com.example.walletpet.core.ui.components.Chip
import com.example.walletpet.core.ui.components.DialogoAviso
import com.example.walletpet.core.ui.components.DialogoWallet
import com.example.walletpet.core.ui.components.TextoDialogo
import com.example.walletpet.core.ui.components.TituloDialogo
import com.example.walletpet.core.ui.theme.*
import com.example.walletpet.presentation.login.viewmodel.*

@Composable
fun LoginScreen(viewModel: LoginViewModel = viewModel(factory = LoginViewModel.Factory)) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var usuario by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmar by rememberSaveable { mutableStateOf("") }
    val version = rememberVersionApp()
    val abrirRespaldoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.prevalidarRespaldo(uri)
    }

    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(VerdeSplash1, Crema))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(painterResource(R.drawable.gato_normal), contentDescription = "WalletPet", Modifier.height(150.dp))
            Spacer(Modifier.height(8.dp))
            Text(
                "WALLET PET",
                color = Color.White,
                fontFamily = FuenteTitulo,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp
            )
            Spacer(Modifier.height(20.dp))

            // Tarjeta blanca con el formulario
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(1.dp, BordeTan, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Chip("Iniciar sesión", !state.modoRegistro, Modifier.weight(1f)) { viewModel.cambiarModo(false) }
                    Chip("Crear cuenta", state.modoRegistro, Modifier.weight(1f)) { viewModel.cambiarModo(true) }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    if (state.modoRegistro) "Crea tu cuenta y adopta a tu gatito" else "¡Tu gatito te extrañó!",
                    color = Naranja,
                    fontFamily = FuenteTitulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))

                CampoLogin(usuario, { usuario = it; viewModel.limpiarError() }, "Usuario")
                Spacer(Modifier.height(10.dp))
                CampoLogin(password, { password = it; viewModel.limpiarError() }, "Contraseña", esPassword = true)
                if (state.modoRegistro) {
                    Spacer(Modifier.height(10.dp))
                    CampoLogin(confirmar, { confirmar = it; viewModel.limpiarError() }, "Confirmar contraseña", esPassword = true)
                }

                state.error?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(it, color = RosaHambre, fontSize = 13.sp, textAlign = TextAlign.Center)
                }

                Spacer(Modifier.height(18.dp))
                if (state.cargando) {
                    CircularProgressIndicator(color = Oliva)
                } else {
                    BotonOliva(
                        if (state.modoRegistro) "Crear cuenta" else "Entrar",
                        { viewModel.enviar(usuario, password, confirmar) },
                        Modifier.fillMaxWidth().height(50.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    if (state.modoRegistro) "¿Ya tienes cuenta? Inicia sesión" else "¿No tienes cuenta? Créala aquí",
                    modifier = Modifier.clickable { viewModel.cambiarModo(!state.modoRegistro) }.padding(4.dp),
                    color = OlivaOscuro,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "¿Cambias de celular? Importar respaldo",
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(CremaPill)
                    .border(1.dp, BordeTan, RoundedCornerShape(50))
                    .clickable(enabled = !state.cargando) {
                        abrirRespaldoLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                color = OlivaOscuro,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            // Versionado: se lee solo de build.gradle.kts
            Text("WalletPet v$version", color = OlivaOscuro, fontSize = 12.sp)
        }
    }

    when (val dialogo = state.dialogoRespaldo) {
        null -> Unit
        is DialogoRespaldoLogin.ConfirmarImportar -> DialogoWallet(viewModel::cerrarDialogoRespaldo) {
            TituloDialogo("¿Importar respaldo?")
            Spacer(Modifier.height(10.dp))
            TextoDialogo(
                "Se reemplazarán todos los datos actuales: metas, ahorros, movimientos, mascota, compras y cuentas.",
                centrado = false
            )
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonClaro("Cancelar", viewModel::cerrarDialogoRespaldo, Modifier.weight(1f))
                BotonOliva(
                    "Importar",
                    { viewModel.confirmarImportarRespaldo(dialogo.datos) },
                    Modifier.weight(1f)
                )
            }
        }
        is DialogoRespaldoLogin.Aviso -> DialogoAviso(
            titulo = dialogo.titulo,
            texto = dialogo.texto,
            onCerrar = viewModel::cerrarDialogoRespaldo
        )
    }
}

/** Campo de texto con el estilo de la app. Si es contraseña, oculta el texto y tiene botón para verla. */
@Composable
private fun CampoLogin(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    esPassword: Boolean = false
) {
    var visible by remember { mutableStateOf(false) }
    val botonVer: (@Composable () -> Unit)? = if (esPassword) {
        {
            Text(
                if (visible) "Ocultar" else "Ver",
                modifier = Modifier.clickable { visible = !visible }.padding(8.dp),
                color = OlivaOscuro,
                fontSize = 12.sp
            )
        }
    } else null
    TextField(
        value = valor,
        onValueChange = onCambio,
        placeholder = { Text(etiqueta, color = OlivaOscuro.copy(alpha = 0.5f)) },
        singleLine = true,
        visualTransformation = if (esPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (esPassword) KeyboardType.Password else KeyboardType.Text,
            imeAction = ImeAction.Next
        ),
        trailingIcon = botonVer,
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = FondoCampo,
            unfocusedContainerColor = FondoCampo,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = OlivaOscuro,
            unfocusedTextColor = OlivaOscuro
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
