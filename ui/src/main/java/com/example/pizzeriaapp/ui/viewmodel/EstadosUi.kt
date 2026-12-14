package com.example.pizzeriaapp.ui.viewmodel

// Estados que los ViewModel publican y las vistas dibujan. Son datos simples, sin nada de Compose.

// Pantallas de la app. Cada una define su titulo, su opcion de menu y el mensaje que se muestra al cargarla.
enum class Pantalla(val titulo: String, val opcionMenu: String, val mensajeCarga: String) {
    INICIO("Pizzer\u00EDa", "Inicio", "Generando resumen..."),
    PEDIDOS("Pedidos", "Gesti\u00F3n de pedidos", "Cargando pedidos..."),
    NUEVO_PEDIDO("Nuevo pedido", "Nuevo pedido", "Cargando formulario..."),
    CLIENTES("Clientes", "Gesti\u00F3n de clientes", "Cargando clientes..."),
    REPARTIDORES("Repartidores", "Seguimiento de repartidores", "Cargando repartidores..."),
    PRODUCTOS("Productos", "Gesti\u00F3n de productos", "Cargando productos...")
}

// Estado de la notificacion de progreso.
// pantallaCompleta = true usa el indicador circular; false usa la barra lineal y deja visible el formulario.
data class EstadoCarga(
    val activa: Boolean = false,
    val mensaje: String = "",
    val pantallaCompleta: Boolean = false
)

// Mensaje corto para mostrar en pantalla (exito o error).
// Para ocultarlo se cambia visible a false: el texto se conserva mientras dura el Fade Out.
data class Aviso(val texto: String, val esError: Boolean, val visible: Boolean = true)

// Textos listos para mostrar: las vistas no necesitan conocer las clases del modelo.
data class ClienteUi(val nombre: String, val correo: String, val telefono: String)

data class OpcionProducto(val nombre: String, val etiqueta: String)

data class ProductoUi(val nombre: String, val detalle: String, val promocion: String?)

// accion es el texto del boton que avanza el pedido; null si ya no puede avanzar.
data class PedidoUi(
    val id: String,
    val cliente: String,
    val detalle: String,
    val estado: String,
    val total: String,
    val accion: String?,
    val cancelable: Boolean,
    val destacado: Boolean = false
)

data class PedidosUiState(
    val pedidos: List<PedidoUi> = emptyList(),
    val opciones: List<OpcionProducto> = emptyList(),
    val clientes: List<String> = emptyList()
)

data class RepartidorUi(val nombre: String, val telefono: String, val estado: String, val pedidos: List<String>)
