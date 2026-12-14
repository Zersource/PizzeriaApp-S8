package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.datos.model.Cliente
import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.model.Pedido
import com.example.pizzeriaapp.datos.model.Producto
import com.example.pizzeriaapp.datos.model.textoCompartir
import com.example.pizzeriaapp.datos.repository.RepositorioClientes
import com.example.pizzeriaapp.datos.repository.RepositorioPedidos
import com.example.pizzeriaapp.datos.repository.RepositorioProductos
import com.example.pizzeriaapp.utilidades.Fecha
import com.example.pizzeriaapp.utilidades.Resultado
import com.example.pizzeriaapp.utilidades.formatoPesos
import com.example.pizzeriaapp.utilidades.intentar
import com.example.pizzeriaapp.utilidades.validarFormularioPedido
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

// Listado de pedidos y formulario de un pedido nuevo.
class PedidosViewModel(
    private val clientes: RepositorioClientes,
    private val pedidos: RepositorioPedidos,
    private val productos: RepositorioProductos,
    private val prepararDatos: suspend () -> Unit,
    private val hoy: () -> Fecha = { Fecha.hoy() }
) : ViewModelConProgreso() {

    private val _estado = MutableLiveData(PedidosUiState())
    val estado: LiveData<PedidosUiState> = _estado

    // Avisos de una sola vez para la Activity: debe iniciar el servicio o cambiar de pantalla.
    private val _porSeguir = MutableLiveData<String?>(null)
    val porSeguir: LiveData<String?> = _porSeguir

    private val _creado = MutableLiveData<String?>(null)
    val creado: LiveData<String?> = _creado

    private var actuales: List<Pedido> = emptyList()
    private var registrados: List<Cliente> = emptyList()
    private var catalogo: List<Producto> = emptyList()
    private var destacado: String? = null

    init {
        // Si el servicio cambia un pedido, la lista abierta se actualiza sola.
        viewModelScope.launch {
            pedidos.cambios.drop(1).collect { publicar(pedidos.obtenerActuales()) }
        }
    }

    fun cargar(mensaje: String = Pantalla.PEDIDOS.mensajeCarga) {
        if (cargando) return
        ejecutarConProgreso(mensaje, pantallaCompleta = true) {
            prepararDatos()
            catalogo = productos.obtenerTodos()
            registrados = clientes.obtenerActuales()
            publicar(pedidos.obtenerActuales())
        }
    }

    // La aplicacion se abrio desde un enlace de confirmacion.
    fun abrirEnlace(id: String?) {
        if (id == null) {
            mostrarAviso("El enlace no corresponde a un pedido v\u00E1lido.", true)
            return
        }
        viewModelScope.launch {
            prepararDatos()
            val pedido = pedidos.buscar(id)
            if (pedido == null) {
                mostrarAviso("No existe el pedido $id.", true)
            } else {
                destacado = id
                publicar(pedidos.obtenerActuales())
                mostrarAviso("Confirmaci\u00F3n abierta: $id, ${pedido.estado.etiqueta}.", false)
            }
        }
    }

    // cantidad es la cantidad de unidades de cada producto marcado.
    fun crearPedido(nombreCliente: String, cantidad: String, direccion: String, seleccion: List<String>) {
        if (cargando) return
        val errores = validarFormularioPedido(
            nombreCliente, registrados.map { it.nombre }, cantidad, direccion, seleccion.size
        )
        val cliente = registrados.lastOrNull { it.nombre.equals(nombreCliente.trim(), ignoreCase = true) }
        if (!errores.valido || cliente == null) {
            mostrarAviso("Revisa los campos marcados en el formulario.", true)
            return
        }
        ocultarAviso()
        ejecutarConProgreso("Guardando pedido...", pantallaCompleta = false) {
            val elegidos = productos.buscarPorNombres(seleccion)
            val unidades = elegidos.flatMap { producto -> List(cantidad.trim().toInt()) { producto } }
            when (val resultado = intentar { pedidos.registrar(cliente, unidades, hoy(), direccion.trim()) }) {
                is Resultado.Exito -> {
                    mostrarAviso("Pedido ${resultado.valor.id} creado para ${cliente.nombre}", false)
                    _creado.value = resultado.valor.id
                }
                is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            }
        }
    }

    fun avanzar(id: String) {
        if (cargando) return
        viewModelScope.launch {
            when (val resultado = intentar { pedidos.avanzar(id) }) {
                is Resultado.Exito -> {
                    mostrarAviso("Pedido $id: ${resultado.valor.estado.etiqueta}", false)
                    _porSeguir.value = id
                }
                is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            }
        }
    }

    fun cancelar(id: String) {
        if (cargando) return
        viewModelScope.launch {
            when (val resultado = intentar { pedidos.cancelar(id) }) {
                is Resultado.Exito -> mostrarAviso("Pedido $id cancelado", false)
                is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            }
        }
    }

    fun textoParaCompartir(id: String): String? = actuales.find { it.id == id }?.let(::textoCompartir)

    fun seguimientoIniciado() {
        _porSeguir.value = null
    }

    fun creacionAtendida() {
        _creado.value = null
    }

    // Convierte los objetos del modelo en textos para la vista.
    private fun publicar(lista: List<Pedido>) {
        actuales = lista
        _estado.value = PedidosUiState(
            pedidos = lista.map { pedido ->
                PedidoUi(
                    id = pedido.id,
                    cliente = pedido.cliente.nombre,
                    detalle = "${pedido.id} - ${pedido.productos.size} producto(s) - ${pedido.fecha}\n${pedido.direccion}",
                    estado = pedido.estado.etiqueta,
                    total = "Total: ${formatoPesos(pedido.total)}",
                    accion = when (pedido.estado) {
                        EstadoPedido.EN_PREPARACION -> "Enviar a reparto"
                        EstadoPedido.EN_CAMINO -> "Marcar entregado"
                        EstadoPedido.ENTREGADO, EstadoPedido.CANCELADO -> null
                    },
                    cancelable = pedido.estado.puedeCancelarse,
                    destacado = pedido.id == destacado
                )
            },
            opciones = catalogo.map { OpcionProducto(it.nombre, "$it - ${formatoPesos(it.precio)}") },
            clientes = registrados.map { it.nombre }
        )
    }
}
