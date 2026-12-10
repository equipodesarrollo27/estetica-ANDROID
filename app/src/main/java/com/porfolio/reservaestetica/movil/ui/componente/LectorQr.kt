package com.porfolio.reservaestetica.movil.ui.componente

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.porfolio.reservaestetica.movil.R
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

// Mostrar la cámara y leer el primer código QR que aparezca (RFM-02, RNFM-09)
@OptIn(ExperimentalGetImage::class)
@Composable
fun LectorQr(
    // Acción que recibe el texto leído del QR (se llama una sola vez)
    alLeerCodigo: (String) -> Unit,
    // Tamaño y posición de la vista de la cámara
    modifier: Modifier = Modifier
) {
    // Contexto de Android para la cámara y los permisos
    val contexto = LocalContext.current
    // Ciclo de vida al que se ata la cámara (se apaga al salir de la pantalla)
    val propietarioCicloVida = LocalLifecycleOwner.current
    // Indicar si el usuario ya dio el permiso de cámara
    var tienePermiso by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    // Lanzador del diálogo del sistema que pide el permiso de cámara
    val lanzadorPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        tienePermiso = concedido
    }

    // Pedir el permiso de cámara recién al abrir el lector
    LaunchedEffect(Unit) {
        if (!tienePermiso) lanzadorPermiso.launch(Manifest.permission.CAMERA)
    }

    // Mostrar el motivo y el botón para volver a pedir el permiso si fue rechazado
    if (!tienePermiso) {
        Column(
            modifier = modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = stringResource(R.string.permiso_camara_mensaje))
            BotonAccion(
                texto = stringResource(R.string.permiso_camara_boton),
                alPulsar = { lanzadorPermiso.launch(Manifest.permission.CAMERA) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        return
    }

    // Última versión de la acción recibida, para usarla desde el análisis de la cámara
    val alLeerCodigoActual by rememberUpdatedState(alLeerCodigo)
    // Vista de Android donde se dibuja la imagen de la cámara
    val vistaPrevia = remember { PreviewView(contexto) }

    // Encender la cámara con el análisis de QR y apagarla al salir de la pantalla
    DisposableEffect(propietarioCicloVida) {
        // Lector de ML Kit configurado solo para códigos QR
        val lectorCodigos = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
        )
        // Hilo donde se analizan las imágenes, fuera del hilo de la interfaz
        val ejecutorAnalisis = Executors.newSingleThreadExecutor()
        // Marcar que ya se leyó un código, para avisar una sola vez
        val codigoYaLeido = AtomicBoolean(false)
        // Análisis de imágenes que descarta las viejas si el lector se atrasa
        val analisisImagen = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()

        // Buscar un QR en cada imagen de la cámara
        analisisImagen.setAnalyzer(ejecutorAnalisis) { imagenProxy ->
            // Imagen de la cámara en el formato que usa ML Kit
            val imagenMedia = imagenProxy.image
            // Saltar la imagen si no tiene datos o si ya se leyó un código
            if (imagenMedia == null || codigoYaLeido.get()) {
                imagenProxy.close()
                return@setAnalyzer
            }
            // Imagen de entrada para ML Kit con su rotación
            val imagenEntrada = InputImage.fromMediaImage(imagenMedia, imagenProxy.imageInfo.rotationDegrees)
            lectorCodigos.process(imagenEntrada)
                .addOnSuccessListener { codigos ->
                    // Texto del primer QR encontrado en la imagen
                    val valorCodigo = codigos.firstOrNull()?.rawValue
                    // Avisar el código leído una sola vez
                    if (valorCodigo != null && codigoYaLeido.compareAndSet(false, true)) {
                        alLeerCodigoActual(valorCodigo)
                    }
                }
                .addOnCompleteListener { imagenProxy.close() }
        }

        // Tarea que entrega el proveedor de cámaras del sistema
        val futuroProveedor = ProcessCameraProvider.getInstance(contexto)
        // Atar la vista previa y el análisis a la cámara trasera cuando el proveedor esté listo
        futuroProveedor.addListener({
            // Proveedor de cámaras ya disponible
            val proveedorCamara = futuroProveedor.get()
            // Caso de uso que muestra la imagen en la vista previa
            val vistaCamara = Preview.Builder().build().also { vista ->
                vista.setSurfaceProvider(vistaPrevia.surfaceProvider)
            }
            proveedorCamara.unbindAll()
            proveedorCamara.bindToLifecycle(
                propietarioCicloVida,
                CameraSelector.DEFAULT_BACK_CAMERA,
                vistaCamara,
                analisisImagen
            )
        }, ContextCompat.getMainExecutor(contexto))

        // Apagar la cámara y liberar el lector al salir
        onDispose {
            if (futuroProveedor.isDone) futuroProveedor.get().unbindAll()
            lectorCodigos.close()
            ejecutorAnalisis.shutdown()
        }
    }

    // Mostrar la imagen de la cámara
    AndroidView(factory = { vistaPrevia }, modifier = modifier)
}
