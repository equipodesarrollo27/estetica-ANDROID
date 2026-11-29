package com.porfolio.reservaestetica.movil.ui.tema

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Aplicar el tema de Material 3 a todas las pantallas, en modo claro u oscuro según el celular
@Composable
fun ReservaEsteticaMovilTema(content: @Composable () -> Unit) {
    // Indicar si el celular está en modo oscuro
    val esModoOscuro = isSystemInDarkTheme()
    // Guardar el contexto para leer los colores del sistema
    val contexto = LocalContext.current
    // Elegir los colores: los del fondo de pantalla en Android 12 o superior, o los de Material 3 por defecto
    val esquemaColores = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && esModoOscuro -> dynamicDarkColorScheme(contexto)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(contexto)
        esModoOscuro -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(colorScheme = esquemaColores, content = content)
}
