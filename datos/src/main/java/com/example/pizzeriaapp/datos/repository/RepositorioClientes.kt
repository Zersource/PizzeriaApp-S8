package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cliente

// Contrato de acceso a los clientes. Los ViewModel dependen de esta interfaz, no de la implementacion.
interface RepositorioClientes {
    // true si se registro; false si ya existia un cliente igual (mismo nombre y correo).
    suspend fun registrar(cliente: Cliente): Boolean

    suspend fun estaRegistrado(cliente: Cliente): Boolean

    suspend fun obtenerTodos(): List<Cliente>

    // Lectura inmediata, sin la carga simulada (Content Provider y refrescos).
    suspend fun obtenerActuales(): List<Cliente>
}
