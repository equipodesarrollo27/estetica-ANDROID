package com.porfolio.reservaestetica.movil.datos.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// Clave del DataStore donde se guarda el token cifrado
private val CLAVE_TOKEN = stringPreferencesKey("token")

// Nombre de la clave AES dentro del Android Keystore
private const val ALIAS_CLAVE = "clave_token_reservaestetica"

// Algoritmo con el que se cifra el token: AES en modo GCM, sin relleno
private const val TRANSFORMACION = "AES/GCM/NoPadding"

// Largo en bytes del vector de inicio (IV) que GCM antepone al texto cifrado
private const val LARGO_IV = 12

// Largo en bits de la etiqueta de autenticación de GCM
private const val LARGO_ETIQUETA_GCM = 128

// Crear una sola instancia del DataStore "sesion" para toda la app
private val Context.almacenSesion: DataStore<Preferences> by preferencesDataStore(name = "sesion")

// Guardar, leer y borrar el token de la sesión, cifrado con el Android Keystore (RNFM-08)
class SesionAlmacen(
    // Contexto de la aplicación con el que se abre el DataStore
    private val contexto: Context
) {

    // Leer el token guardado (null si no hay sesión o si no se puede descifrar)
    fun obtenerToken(): Flow<String?> =
        contexto.almacenSesion.data
            // Tomar un almacén vacío si el archivo no se puede leer
            .catch { excepcion ->
                if (excepcion is IOException) emit(emptyPreferences()) else throw excepcion
            }
            .map { preferencias -> preferencias[CLAVE_TOKEN]?.let { tokenCifrado -> descifrar(tokenCifrado) } }

    // Guardar el token cifrado al registrarse o iniciar sesión
    suspend fun guardarToken(token: String) {
        // Texto cifrado que se guarda en el DataStore
        val tokenCifrado = cifrar(token)
        contexto.almacenSesion.edit { preferencias -> preferencias[CLAVE_TOKEN] = tokenCifrado }
    }

    // Borrar el token al cerrar la sesión o cuando el back lo rechaza (RFM-05, RFM-06)
    suspend fun borrarToken() {
        contexto.almacenSesion.edit { preferencias -> preferencias.remove(CLAVE_TOKEN) }
    }

    // Recuperar la clave AES del Keystore o crearla la primera vez
    private fun obtenerClave(): SecretKey {
        // Almacén de claves del sistema, donde la clave no puede extraerse
        val almacenClaves = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        // Devolver la clave si ya fue creada
        (almacenClaves.getKey(ALIAS_CLAVE, null) as? SecretKey)?.let { claveExistente -> return claveExistente }
        // Generador de la clave AES de 256 bits para cifrar y descifrar con GCM
        val generadorClave = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generadorClave.init(
            KeyGenParameterSpec.Builder(
                ALIAS_CLAVE,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generadorClave.generateKey()
    }

    // Cifrar el texto y devolver en Base64 el IV seguido del texto cifrado
    private fun cifrar(texto: String): String {
        // Cifrador AES/GCM con un IV nuevo generado por el sistema
        val cifrador = Cipher.getInstance(TRANSFORMACION)
        cifrador.init(Cipher.ENCRYPT_MODE, obtenerClave())
        // Bytes del texto ya cifrado
        val bytesCifrados = cifrador.doFinal(texto.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(cifrador.iv + bytesCifrados, Base64.NO_WRAP)
    }

    // Descifrar el texto guardado; devolver null si está dañado o la clave ya no existe
    private fun descifrar(textoCifrado: String): String? =
        try {
            // Bytes guardados: primero el IV y después el texto cifrado
            val bytesGuardados = Base64.decode(textoCifrado, Base64.NO_WRAP)
            // Vector de inicio con el que se cifró el token
            val vectorInicio = bytesGuardados.copyOfRange(0, LARGO_IV)
            // Cifrador AES/GCM preparado para descifrar con ese IV
            val cifrador = Cipher.getInstance(TRANSFORMACION)
            cifrador.init(Cipher.DECRYPT_MODE, obtenerClave(), GCMParameterSpec(LARGO_ETIQUETA_GCM, vectorInicio))
            String(cifrador.doFinal(bytesGuardados, LARGO_IV, bytesGuardados.size - LARGO_IV), Charsets.UTF_8)
        } catch (excepcion: GeneralSecurityException) {
            null
        } catch (excepcion: IllegalArgumentException) {
            null
        }
}
