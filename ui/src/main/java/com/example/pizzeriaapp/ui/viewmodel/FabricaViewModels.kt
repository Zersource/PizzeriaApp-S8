package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pizzeriaapp.datos.repository.ContenedorDatos

// Crea cada ViewModel entregandole solo los repositorios que usa.
fun fabricaViewModels(datos: ContenedorDatos): ViewModelProvider.Factory = viewModelFactory {
    initializer { MainViewModel(datos.clientes, datos.pedidos) { datos.prepararDatos() } }
    initializer { RegistroViewModel(datos.clientes) { datos.prepararDatos() } }
    initializer { PedidosViewModel(datos.clientes, datos.pedidos, datos.productos, { datos.prepararDatos() }) }
    initializer { RepartidoresViewModel(datos.repartidores, datos.pedidos) { datos.prepararDatos() } }
    initializer { ConsultaViewModel(datos.productos) }
}
