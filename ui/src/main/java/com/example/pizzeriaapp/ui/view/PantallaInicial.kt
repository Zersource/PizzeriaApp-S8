package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.R
import com.example.pizzeriaapp.ui.viewmodel.Pantalla

// Pantalla principal: logotipo, descripcion, resumen y botones de navegacion.
@Composable
fun PantallaInicial(resumen: String, onGenerar: () -> Unit, onNavegar: (Pantalla) -> Unit) {
    ListaPantalla {
        item {
            Image(
                painter = painterResource(R.drawable.logo_pizzeria),
                contentDescription = "Logotipo de la pizzer\u00EDa",
                modifier = Modifier.size(112.dp)
            )
        }
        item {
            Text(
                text = "Bienvenidos a la mejor pizzer\u00EDa de la ciudad",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = anchoContenido.fillMaxWidth()
            )
        }
        item {
            Text(
                text = "Registra clientes y pedidos, sigue a los repartidores y avisa a tus clientes.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = anchoContenido.fillMaxWidth()
            )
        }
        item { TarjetaResumen(resumen, anchoContenido) }
        item {
            Button(onClick = { onNavegar(Pantalla.PEDIDOS) }, modifier = anchoContenido.fillMaxWidth()) {
                Text("Pedidos")
            }
        }
        item {
            Button(onClick = { onNavegar(Pantalla.CLIENTES) }, modifier = anchoContenido.fillMaxWidth()) {
                Text("Clientes")
            }
        }
        item {
            Button(onClick = { onNavegar(Pantalla.REPARTIDORES) }, modifier = anchoContenido.fillMaxWidth()) {
                Text("Repartidores")
            }
        }
        item {
            FilledTonalButton(onClick = { onNavegar(Pantalla.NUEVO_PEDIDO) }, modifier = anchoContenido.fillMaxWidth()) {
                Text("Nuevo pedido")
            }
        }
        item { OutlinedButton(onClick = onGenerar) { Text("Generar resumen") } }
    }
}
