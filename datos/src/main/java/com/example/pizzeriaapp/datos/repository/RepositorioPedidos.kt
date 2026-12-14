package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cliente
import com.example.pizzeriaapp.datos.model.Pedido
import com.example.pizzeriaapp.datos.model.Producto
import com.example.pizzeriaapp.utilidades.Fecha
import kotlinx.coroutines.flow.StateFlow

// Contrato de acceso a los pedidos.
interface RepositorioPedidos {
    // Sube en uno con cada cambio, para que las pantallas abiertas se actualicen.
    val cambios: StateFlow<Int>

    // Lanza IllegalArgumentException si el cliente no esta registrado o el pedido no tiene productos.
    suspend fun registrar(cliente: Cliente, productos: List<Producto>, fecha: Fecha, direccion: String = ""): Pedido

    suspend fun obtenerTodos(): List<Pedido>

    // Lectura inmediata, sin la carga simulada.
    suspend fun obtenerActuales(): List<Pedido>

    suspend fun buscar(id: String): Pedido?

    // Lanzan IllegalArgumentException si el pedido no existe o su estado no lo permite.
    suspend fun avanzar(id: String): Pedido

    suspend fun cancelar(id: String): Pedido
}
