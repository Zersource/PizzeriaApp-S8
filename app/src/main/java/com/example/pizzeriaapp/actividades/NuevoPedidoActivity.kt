package com.example.pizzeriaapp.actividades

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.ui.view.PantallaNuevoPedido
import com.example.pizzeriaapp.ui.viewmodel.Pantalla
import com.example.pizzeriaapp.ui.viewmodel.PedidosUiState
import com.example.pizzeriaapp.ui.viewmodel.PedidosViewModel

// Formulario de un pedido nuevo.
class NuevoPedidoActivity : BaseActivity(Pantalla.NUEVO_PEDIDO) {

    private val viewModel: PedidosViewModel by viewModels { fabrica }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mostrar(viewModel) { ocupado ->
            val estado by viewModel.estado.observeAsState(PedidosUiState())
            PantallaNuevoPedido(estado.opciones, estado.clientes, !ocupado, viewModel::crearPedido)
        }
        viewModel.creado.observe(this) { id ->
            if (id != null) {
                viewModel.creacionAtendida()
                startActivity(Intent(this, PedidosActivity::class.java))
                finish()
            }
        }
        // Al girar el dispositivo el ViewModel conserva los datos y no se vuelve a cargar.
        if (viewModel.estado.value?.opciones.isNullOrEmpty()) viewModel.cargar(Pantalla.NUEVO_PEDIDO.mensajeCarga)
    }
}
