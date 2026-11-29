package com.porfolio.reservaestetica.movil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.porfolio.reservaestetica.movil.ui.pantalla.BienvenidaPantalla
import com.porfolio.reservaestetica.movil.ui.tema.ReservaEsteticaMovilTema

// Mostrar la pantalla de entrada de la app con el tema de ReservaEstética
class ActividadPrincipal : ComponentActivity() {

    // Crear la actividad y cargar el contenido de Compose
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dibujar la app de borde a borde, debajo de las barras del sistema
        enableEdgeToEdge()
        // Cargar la pantalla inicial dentro del tema de la app
        setContent {
            ReservaEsteticaMovilTema {
                BienvenidaPantalla()
            }
        }
    }
}
