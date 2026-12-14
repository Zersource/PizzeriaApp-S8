package com.example.pizzeriaapp.ui.view

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import com.example.pizzeriaapp.ui.viewmodel.Pantalla

// Icono representativo de cada opcion del menu.
private fun iconoDe(pantalla: Pantalla): ImageVector = when (pantalla) {
    Pantalla.INICIO -> Icons.Filled.Home
    Pantalla.CLIENTES -> Icons.Filled.Person
    Pantalla.PRODUCTOS -> Icons.AutoMirrored.Filled.List
    Pantalla.PEDIDOS -> Icons.Filled.ShoppingCart
    Pantalla.NUEVO_PEDIDO -> Icons.Filled.Add
    Pantalla.REPARTIDORES -> Icons.Filled.LocationOn
}

// Barra superior con flecha para volver y boton que abre el menu desplegable.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(actual: Pantalla, habilitada: Boolean, onSeleccionar: (Pantalla) -> Unit) {
    var menuAbierto by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text(text = actual.titulo, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            if (actual != Pantalla.INICIO) {
                IconButton(onClick = { onSeleccionar(Pantalla.INICIO) }, enabled = habilitada) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver al inicio")
                }
            }
        },
        actions = {
            // El Box ancla el menu justo bajo su boton.
            Box {
                IconButton(onClick = { menuAbierto = true }, enabled = habilitada) {
                    Icon(Icons.Filled.Menu, contentDescription = "Abrir men\u00FA")
                }
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    Pantalla.entries.forEach { destino ->
                        DropdownMenuItem(
                            text = { Text(destino.opcionMenu) },
                            leadingIcon = { Icon(iconoDe(destino), contentDescription = null) },
                            trailingIcon = {
                                if (destino == actual) {
                                    Icon(Icons.Filled.Check, contentDescription = "Pantalla actual")
                                }
                            },
                            onClick = {
                                menuAbierto = false
                                onSeleccionar(destino)
                            }
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    )
}
