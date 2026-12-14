package com.example.pizzeriaapp.datos.repository

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Unico lugar donde se eligen las implementaciones. Toda la app comparte estas instancias.
class ContenedorDatos {
    val clientes: RepositorioClientes = ClientesEnMemoria()
    val repartidores: RepositorioRepartidores = RepartidoresEnMemoria()
    val pedidos: RepositorioPedidos = PedidosEnMemoria(clientes, repartidores)
    val productos: RepositorioProductos = ProductosEnMemoria()

    private val mutex = Mutex()

    // Carga los datos de ejemplo una sola vez, sin importar quien los pida primero
    // (una pantalla, un enlace externo o el Content Provider).
    suspend fun prepararDatos() = mutex.withLock { cargarDatosIniciales(clientes, pedidos) }
}
