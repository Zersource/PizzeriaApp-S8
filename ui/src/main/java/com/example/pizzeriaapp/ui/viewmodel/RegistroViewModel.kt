package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.pizzeriaapp.datos.model.Cliente
import com.example.pizzeriaapp.datos.model.crearCliente
import com.example.pizzeriaapp.datos.repository.RepositorioClientes
import com.example.pizzeriaapp.utilidades.Resultado

// Registro y listado de clientes.
class RegistroViewModel(
    private val clientes: RepositorioClientes,
    private val prepararDatos: suspend () -> Unit
) : ViewModelConProgreso() {

    private val _clientes = MutableLiveData<List<ClienteUi>>(emptyList())
    val listaClientes: LiveData<List<ClienteUi>> = _clientes

    fun cargar() {
        if (cargando) return
        ejecutarConProgreso(Pantalla.CLIENTES.mensajeCarga, pantallaCompleta = true) {
            prepararDatos()
            publicar(clientes.obtenerTodos())
        }
    }

    fun registrarCliente(nombre: String, correo: String, telefono: String) {
        if (cargando) return
        when (val resultado = crearCliente(nombre, correo, telefono)) {
            is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            is Resultado.Exito -> guardar(resultado.valor)
        }
    }

    private fun guardar(cliente: Cliente) {
        ocultarAviso()
        ejecutarConProgreso("Registrando cliente...", pantallaCompleta = false) {
            val registrado = clientes.registrar(cliente)
            publicar(clientes.obtenerTodos())
            if (registrado) {
                mostrarAviso("Cliente registrado: ${cliente.nombre}", false)
            } else {
                mostrarAviso("Ese cliente ya est\u00E1 registrado (mismo nombre y correo).", true)
            }
        }
    }

    private fun publicar(lista: List<Cliente>) {
        _clientes.value = lista.map { ClienteUi(it.nombre, it.correo, it.telefono) }
    }
}
