package com.example.pizzeriaapp.datos.model

import com.example.pizzeriaapp.utilidades.crearEnlacePedido
import com.example.pizzeriaapp.utilidades.formatoPesos

// Texto que se comparte con otra aplicacion (correo, mensaje de texto, etc.).
fun textoCompartir(pedido: Pedido): String =
    "Pedido ${pedido.id} de ${pedido.cliente.nombre}\n" +
        "Estado: ${pedido.estado.etiqueta}\n" +
        "Productos: ${pedido.productos.joinToString { it.nombre }}\n" +
        "Total: ${formatoPesos(pedido.total)}\n" +
        "Confirmaci\u00F3n: ${crearEnlacePedido(pedido.id)}"

// Aviso para el cliente. Solo hay aviso cuando el pedido va en camino o ya llego.
fun avisoParaCliente(pedido: Pedido): String? = when (pedido.estado) {
    EstadoPedido.EN_CAMINO ->
        "${pedido.cliente.nombre}, tu pedido ${pedido.id} va en camino con ${pedido.repartidor?.nombre ?: "nuestro repartidor"}."
    EstadoPedido.ENTREGADO -> "${pedido.cliente.nombre}, tu pedido ${pedido.id} ha llegado."
    EstadoPedido.EN_PREPARACION, EstadoPedido.CANCELADO -> null
}
