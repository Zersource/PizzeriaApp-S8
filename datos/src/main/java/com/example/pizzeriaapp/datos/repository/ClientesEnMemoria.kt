package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cliente
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Guarda los clientes en una lista local. El Mutex evita que dos corrutinas se pisen.
class ClientesEnMemoria : RepositorioClientes {
    private val mutex = Mutex()
    private val clientes = mutableListOf<Cliente>()

    override suspend fun registrar(cliente: Cliente): Boolean = mutex.withLock {
        if (clientes.contains(cliente)) false else clientes.add(cliente)
    }

    override suspend fun estaRegistrado(cliente: Cliente): Boolean = mutex.withLock {
        clientes.contains(cliente)
    }

    override suspend fun obtenerTodos(): List<Cliente> {
        delay(TIEMPO_CARGA_MS)
        return obtenerActuales()
    }

    override suspend fun obtenerActuales(): List<Cliente> = mutex.withLock { clientes.toList() }
}
