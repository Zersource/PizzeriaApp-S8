package com.example.pizzeriaapp.actividades

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.ui.view.PantallaClientes
import com.example.pizzeriaapp.ui.viewmodel.Pantalla
import com.example.pizzeriaapp.ui.viewmodel.RegistroViewModel

// Gestion de clientes.
class ClientesActivity : BaseActivity(Pantalla.CLIENTES) {

    private val viewModel: RegistroViewModel by viewModels { fabrica }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mostrar(viewModel) { ocupado ->
            val clientes by viewModel.listaClientes.observeAsState(emptyList())
            PantallaClientes(clientes, !ocupado, viewModel::registrarCliente)
        }
        // Al girar el dispositivo el ViewModel conserva los datos y no se vuelve a cargar.
        if (viewModel.listaClientes.value.isNullOrEmpty()) viewModel.cargar()
    }
}
