package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.pizzeriaapp.ui.viewmodel.ClienteUi
import com.example.pizzeriaapp.ui.viewmodel.PedidoUi
import com.example.pizzeriaapp.ui.viewmodel.ProductoUi
import com.example.pizzeriaapp.ui.viewmodel.RepartidorUi

// Gestion de clientes: formulario de registro y listado dinamico.
@Composable
fun PantallaClientes(clientes: List<ClienteUi>, habilitado: Boolean, onRegistrar: (String, String, String) -> Unit) {
    ListaPantalla {
        item { TarjetaNuevoCliente(clientes.size, habilitado, onRegistrar, anchoContenido) }
        item { Subtitulo("Clientes registrados (${clientes.size})") }
        items(clientes) { cliente -> FilaCliente(cliente, anchoContenido) }
    }
}

// Gestion de productos: catalogo de la pizzeria.
@Composable
fun PantallaProductos(productos: List<ProductoUi>) {
    ListaPantalla {
        item { Subtitulo("Cat\u00E1logo de productos (${productos.size})") }
        items(productos) { producto -> FilaProducto(producto, anchoContenido) }
    }
}

// Listado de pedidos registrados.
@Composable
fun PantallaPedidos(
    pedidos: List<PedidoUi>,
    onNuevo: () -> Unit,
    onAvanzar: (String) -> Unit,
    onCancelar: (String) -> Unit,
    onCompartir: (String) -> Unit
) {
    ListaPantalla {
        item { Button(onClick = onNuevo) { Text("Nuevo pedido") } }
        item { Subtitulo("Pedidos registrados (${pedidos.size})") }
        items(pedidos, key = { it.id }) { pedido ->
            FilaPedido(pedido, onAvanzar, onCancelar, onCompartir, anchoContenido)
        }
    }
}

// Seguimiento de repartidores.
@Composable
fun PantallaRepartidores(repartidores: List<RepartidorUi>) {
    ListaPantalla {
        item { Subtitulo("Seguimiento de repartidores") }
        items(repartidores, key = { it.nombre }) { repartidor -> FilaRepartidor(repartidor, anchoContenido) }
    }
}
