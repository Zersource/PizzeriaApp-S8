package com.example.pizzeriaapp.datos.model

import com.example.pizzeriaapp.utilidades.Fecha

// Pedido: cliente, productos (un elemento por unidad), fecha, direccion y estado.
// Es inmutable: cambiar de estado entrega una copia nueva.

class Pedido(
    val id: String,
    val cliente: Cliente,
    val productos: List<Producto>,
    val fecha: Fecha,
    val direccion: String = "",
    val estado: EstadoPedido = EstadoPedido.EN_PREPARACION,
    val repartidor: Repartidor? = null
) {
    init {
        require(productos.isNotEmpty()) { "El pedido $id debe tener al menos un producto." }
    }

    val desglose: DesglosePedido = calcularDesglose(productos, fecha)

    val total: Double
        get() = desglose.total

    // Combina dos pedidos del mismo cliente en uno solo y recalcula el total.
    operator fun plus(otro: Pedido): Pedido {
        require(cliente == otro.cliente) {
            "No se pueden combinar pedidos de clientes distintos (${cliente.nombre} y ${otro.cliente.nombre})."
        }
        val fechaCombinada = if (fecha > otro.fecha) fecha else otro.fecha
        return Pedido("$id+${otro.id}", cliente, productos + otro.productos, fechaCombinada, direccion)
    }

    // Pasa al estado siguiente. Al salir a reparto queda asignado el repartidor.
    fun avanzar(asignado: Repartidor? = repartidor): Pedido {
        val nuevo = requireNotNull(estado.siguiente) { "El pedido $id ya no puede avanzar (${estado.etiqueta})." }
        return conEstado(nuevo, asignado)
    }

    fun cancelar(): Pedido {
        require(estado.puedeCancelarse) { "El pedido $id ya no se puede cancelar (${estado.etiqueta})." }
        return conEstado(EstadoPedido.CANCELADO, repartidor)
    }

    private fun conEstado(nuevo: EstadoPedido, asignado: Repartidor?): Pedido =
        Pedido(id, cliente, productos, fecha, direccion, nuevo, asignado)

    // Permite  val (cliente, productos, total) = pedido
    operator fun component1(): Cliente = cliente
    operator fun component2(): List<Producto> = productos
    operator fun component3(): Double = total

    override fun toString(): String = "Pedido $id de ${cliente.nombre}"
}
