package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.viewmodel.ClienteUi
import com.example.pizzeriaapp.ui.viewmodel.PedidoUi
import com.example.pizzeriaapp.ui.viewmodel.ProductoUi
import com.example.pizzeriaapp.ui.viewmodel.RepartidorUi

@Composable
private fun Titulo(texto: String) {
    Text(text = texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun Linea(texto: String) {
    Text(text = texto, style = MaterialTheme.typography.bodyMedium)
}

@Composable
fun FilaCliente(cliente: ClienteUi, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Titulo(cliente.nombre)
            Linea(cliente.correo)
            Linea(cliente.telefono)
        }
    }
}

// Titulo: cliente. Descripcion: estado. Botones: actualizar, cancelar y compartir.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilaPedido(
    pedido: PedidoUi,
    onAvanzar: (String) -> Unit,
    onCancelar: (String) -> Unit,
    onCompartir: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        border = if (pedido.destacado) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Titulo(pedido.cliente)
            Text(
                text = "Estado: ${pedido.estado}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Linea(pedido.detalle)
            Linea(pedido.total)
            // FlowRow pasa los botones a otra linea si la pantalla es angosta.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pedido.accion?.let { accion -> Button(onClick = { onAvanzar(pedido.id) }) { Text(accion) } }
                if (pedido.cancelable) {
                    OutlinedButton(onClick = { onCancelar(pedido.id) }) { Text("Cancelar") }
                }
                TextButton(onClick = { onCompartir(pedido.id) }) { Text("Compartir") }
            }
        }
    }
}

@Composable
fun FilaRepartidor(repartidor: RepartidorUi, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Titulo(repartidor.nombre)
            Linea(repartidor.telefono)
            Text(
                text = repartidor.estado,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            repartidor.pedidos.forEach { Linea(it) }
        }
    }
}

@Composable
fun FilaProducto(producto: ProductoUi, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Titulo(producto.nombre)
            Linea(producto.detalle)
            producto.promocion?.let { promocion ->
                Text(
                    text = promocion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
