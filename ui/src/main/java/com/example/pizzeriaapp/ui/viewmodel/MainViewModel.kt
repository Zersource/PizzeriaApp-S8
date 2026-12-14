package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.pizzeriaapp.datos.model.EstadoPizzeria
import com.example.pizzeriaapp.datos.repository.RepositorioClientes
import com.example.pizzeriaapp.datos.repository.RepositorioPedidos
import com.example.pizzeriaapp.datos.repository.leerEstado

// Pantalla de inicio: resumen de la pizzeria.
class MainViewModel(
    private val clientes: RepositorioClientes,
    private val pedidos: RepositorioPedidos,
    prepararDatos: suspend () -> Unit
) : ViewModelConProgreso() {

    private val _resumen = MutableLiveData(mensajeResumen(EstadoPizzeria()))
    val resumen: LiveData<String> = _resumen

    init {
        ejecutarConProgreso("Cargando datos...", pantallaCompleta = true) {
            prepararDatos()
            actualizarResumen()
        }
    }

    // Vuelve a pedir los datos y recalcula el resumen.
    fun generarResumen() {
        if (cargando) return
        ejecutarConProgreso(Pantalla.INICIO.mensajeCarga, pantallaCompleta = true) { actualizarResumen() }
    }

    private suspend fun actualizarResumen() {
        _resumen.value = mensajeResumen(leerEstado(clientes, pedidos))
    }
}
