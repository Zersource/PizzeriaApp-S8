package com.example.pizzeriaapp.actividades

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.PizzeriaApplication
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.ui.view.PantallaBase
import com.example.pizzeriaapp.ui.viewmodel.EstadoCarga
import com.example.pizzeriaapp.ui.viewmodel.Pantalla
import com.example.pizzeriaapp.ui.viewmodel.ViewModelConProgreso
import com.example.pizzeriaapp.ui.viewmodel.fabricaViewModels

// Parte comun de las actividades: navegacion con intents explicitos y permiso de notificaciones.
abstract class BaseActivity(private val pantalla: Pantalla) : ComponentActivity() {

    protected val fabrica by lazy { fabricaViewModels((application as PizzeriaApplication).contenedor) }

    private val pedirPermiso = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    protected fun mostrar(viewModel: ViewModelConProgreso, contenido: @Composable (ocupado: Boolean) -> Unit) {
        setContent {
            val carga by viewModel.carga.observeAsState(EstadoCarga())
            val aviso by viewModel.aviso.observeAsState()
            PizzeriaAppTheme {
                PantallaBase(pantalla, carga, aviso, ::navegar) { contenido(carga.activa) }
            }
        }
    }

    // El inicio queda siempre abajo en la pila: atras vuelve a el.
    protected fun navegar(destino: Pantalla) {
        if (destino == pantalla) return
        val intent = Intent(this, actividadDe(destino))
        if (destino == Pantalla.INICIO) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        if (pantalla != Pantalla.INICIO) finish()
    }

    // Desde Android 13 las notificaciones necesitan permiso del usuario.
    protected fun pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun actividadDe(destino: Pantalla): Class<out BaseActivity> = when (destino) {
        Pantalla.INICIO -> MainActivity::class.java
        Pantalla.PEDIDOS -> PedidosActivity::class.java
        Pantalla.NUEVO_PEDIDO -> NuevoPedidoActivity::class.java
        Pantalla.CLIENTES -> ClientesActivity::class.java
        Pantalla.REPARTIDORES -> RepartidoresActivity::class.java
        Pantalla.PRODUCTOS -> ProductosActivity::class.java
    }
}
