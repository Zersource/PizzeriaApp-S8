package com.example.pizzeriaapp

import android.app.Application
import android.content.IntentFilter
import android.net.ConnectivityManager
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.datos.repository.ContenedorDatos
import com.example.pizzeriaapp.receptor.ReceptorWifi
import com.example.pizzeriaapp.servicios.Notificaciones

// Mantiene una sola copia de los repositorios y registra el receptor mientras la app vive.
class PizzeriaApplication : Application() {
    val contenedor = ContenedorDatos()

    override fun onCreate() {
        super.onCreate()
        Notificaciones.crearCanales(this)

        // Intent Filter del receptor: solo escucha los cambios de conectividad.
        @Suppress("DEPRECATION")
        val filtro = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        ContextCompat.registerReceiver(this, ReceptorWifi(ReceptorWifi.hayWifi(this)), filtro, ContextCompat.RECEIVER_NOT_EXPORTED)
    }
}
