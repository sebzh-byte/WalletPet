package com.example.walletpet.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.walletpet.R
import com.example.walletpet.domain.model.PetMood

/**
 * Imagen del gato según su humor (lo calcula ReglasMascota):
 * - FELIZ   → ahorras seguido y está alimentado (con brillitos)
 * - NORMAL  → tranquilo (el gato original de la app)
 * - HAMBRE  → su pancita está casi vacía (enojado)
 * - TRISTE  → llevas días sin ahorrar en tus metas (llorando)
 *
 * Si después tienen GIFs animados, pónganlos en res/drawable con el mismo nombre
 * y cambien solo este "when". Coil ya está configurado para animarlos.
 */
@DrawableRes
fun PetMood.imagen(): Int = when (this) {
    PetMood.FELIZ -> R.drawable.gato_feliz
    PetMood.NORMAL -> R.drawable.gato_normal
    PetMood.HAMBRE -> R.drawable.gato_hambre
    PetMood.TRISTE -> R.drawable.gato_triste
}

fun PetMood.descripcion(): String = when (this) {
    PetMood.FELIZ -> "Gatito feliz"
    PetMood.NORMAL -> "Gatito tranquilo"
    PetMood.HAMBRE -> "Gatito enojado porque tiene hambre"
    PetMood.TRISTE -> "Gatito triste"
}

@Composable
fun PetView(mood: PetMood, modifier: Modifier = Modifier) {
    AsyncImage(
        model = mood.imagen(),
        contentDescription = mood.descripcion(),
        placeholder = painterResource(R.drawable.gato_normal),
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}
