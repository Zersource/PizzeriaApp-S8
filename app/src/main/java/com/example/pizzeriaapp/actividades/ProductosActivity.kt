package com.example.pizzeriaapp.actividades

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.ui.view.PantallaProductos
import com.example.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.ui.viewmodel.Pantalla

// Catalogo de productos.
class ProductosActivity : BaseActivity(Pantalla.PRODUCTOS) {

    private val viewModel: ConsultaViewModel by viewModels { fabrica }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mostrar(viewModel) {
            val productos by viewModel.productos.observeAsState(emptyList())
            PantallaProductos(productos)
        }
        // Al girar el dispositivo el ViewModel conserva los datos y no se vuelve a cargar.
        if (viewModel.productos.value.isNullOrEmpty()) viewModel.cargar()
    }
}
