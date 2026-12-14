package com.example.pizzeriaapp.actividades

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeriaapp.ui.view.PantallaInicial
import com.example.pizzeriaapp.ui.viewmodel.MainViewModel
import com.example.pizzeriaapp.ui.viewmodel.Pantalla

// Pantalla principal.
class MainActivity : BaseActivity(Pantalla.INICIO) {

    private val viewModel: MainViewModel by viewModels { fabrica }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mostrar(viewModel) {
            val resumen by viewModel.resumen.observeAsState("")
            PantallaInicial(resumen, viewModel::generarResumen, ::navegar)
        }
        pedirPermisoNotificaciones()
    }

    // Al volver desde otra actividad el resumen se recalcula.
    override fun onRestart() {
        super.onRestart()
        viewModel.generarResumen()
    }
}
