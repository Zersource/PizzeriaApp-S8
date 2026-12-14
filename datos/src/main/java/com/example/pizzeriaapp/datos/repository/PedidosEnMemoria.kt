package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cliente
import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.model.Pedido
import com.example.pizzeriaapp.datos.model.Producto
import com.example.pizzeriaapp.datos.model.Repartidor
import com.example.pizzeriaapp.utilidades.Fecha
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Guarda los pedidos en una lista local. Para saber si el cliente existe consulta la interfaz de clientes.
class PedidosEnMemoria(
    private val clientes: RepositorioClientes,
    private val repartidores: RepositorioRepartidores
) : RepositorioPedidos {
    private val mutex = Mutex()
    private val pedidos = mutableListOf<Pedido>()
    private val _cambios = MutableStateFlow(0)
    override val cambios: StateFlow<Int> = _cambios.asStateFlow()

    override suspend fun registrar(cliente: Cliente, productos: List<Producto>, fecha: Fecha, direccion: String): Pedido {
        require(clientes.estaRegistrado(cliente)) { "El cliente ${cliente.nombre} no esta registrado." }
        val pedido = mutex.withLock {
            Pedido("P-%03d".format(pedidos.size + 1), cliente, productos, fecha, direccion).also { pedidos.add(it) }
        }
        _cambios.update { it + 1 }
        return pedido
    }

    override suspend fun obtenerTodos(): List<Pedido> {
        delay(TIEMPO_CARGA_MS)
        return obtenerActuales()
    }

    override suspend fun obtenerActuales(): List<Pedido> = mutex.withLock { pedidos.toList() }

    override suspend fun buscar(id: String): Pedido? = mutex.withLock { pedidos.find { it.id == id } }

    override suspend fun avanzar(id: String): Pedido {
        val disponibles = repartidores.obtenerTodos()
        return cambiar(id) { pedido ->
            if (pedido.estado == EstadoPedido.EN_PREPARACION) {
                pedido.avanzar(menosOcupado(disponibles))
            } else {
                pedido.avanzar()
            }
        }
    }

    override suspend fun cancelar(id: String): Pedido = cambiar(id) { it.cancelar() }

    // El que tiene menos pedidos en camino. Se llama dentro del mutex.
    private fun menosOcupado(disponibles: List<Repartidor>): Repartidor? =
        disponibles.minByOrNull { repartidor ->
            pedidos.count { it.estado == EstadoPedido.EN_CAMINO && it.repartidor?.nombre == repartidor.nombre }
        }

    private suspend fun cambiar(id: String, transformar: (Pedido) -> Pedido): Pedido {
        val nuevo = mutex.withLock {
            val posicion = pedidos.indexOfFirst { it.id == id }
            require(posicion >= 0) { "No existe el pedido $id." }
            transformar(pedidos[posicion]).also { pedidos[posicion] = it }
        }
        _cambios.update { it + 1 }
        return nuevo
    }
}
