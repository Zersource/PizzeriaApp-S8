package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.viewmodel.OpcionProducto
import com.example.pizzeriaapp.utilidades.validarFormularioPedido

// Formulario de pedido con validacion en tiempo real: los errores aparecen mientras se escribe
// y el boton solo se habilita cuando todo esta correcto.
@Composable
fun PantallaNuevoPedido(
    opciones: List<OpcionProducto>,
    clientes: List<String>,
    habilitado: Boolean,
    onConfirmar: (String, String, String, List<String>) -> Unit
) {
    var cliente by rememberSaveable { mutableStateOf("") }
    var cantidad by rememberSaveable { mutableStateOf("1") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var marcados by rememberSaveable { mutableStateOf(listOf<String>()) }
    val errores = validarFormularioPedido(cliente, clientes, cantidad, direccion, marcados.size)

    ListaPantalla {
        item {
            Card(modifier = anchoContenido.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Campo(
                        valor = cliente,
                        etiqueta = "Cliente registrado",
                        ayuda = "Registrados: ${clientes.joinToString()}",
                        error = errores.cliente.takeIf { cliente.isNotEmpty() },
                        onCambio = { cliente = it }
                    )
                    Campo(
                        valor = cantidad,
                        etiqueta = "Cantidad de cada producto",
                        ayuda = "De 1 a 100",
                        error = errores.cantidad,
                        teclado = KeyboardType.Number,
                        onCambio = { cantidad = it }
                    )
                    Campo(
                        valor = direccion,
                        etiqueta = "Direcci\u00F3n de entrega",
                        ayuda = "Calle y n\u00FAmero",
                        error = errores.direccion.takeIf { direccion.isNotEmpty() },
                        onCambio = { direccion = it }
                    )
                    opciones.forEach { producto ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = producto.nombre in marcados,
                                onCheckedChange = { marcado ->
                                    marcados = if (marcado) marcados + producto.nombre else marcados - producto.nombre
                                }
                            )
                            Text(text = producto.etiqueta)
                        }
                    }
                    errores.productos?.let {
                        Text(text = it, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = { onConfirmar(cliente, cantidad, direccion, marcados) },
                        enabled = habilitado && errores.valido
                    ) {
                        Text("Confirmar pedido")
                    }
                }
            }
        }
    }
}

@Composable
private fun Campo(
    valor: String,
    etiqueta: String,
    ayuda: String,
    error: String?,
    onCambio: (String) -> Unit,
    teclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = { Text(error ?: ayuda) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth()
    )
}
