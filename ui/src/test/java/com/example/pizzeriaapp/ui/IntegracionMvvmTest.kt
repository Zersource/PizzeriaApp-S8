package com.example.pizzeriaapp.ui

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.pizzeriaapp.datos.model.Pizza
import com.example.pizzeriaapp.datos.model.Producto
import com.example.pizzeriaapp.datos.repository.ContenedorDatos
import com.example.pizzeriaapp.datos.repository.RepositorioProductos
import com.example.pizzeriaapp.ui.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.ui.viewmodel.MainViewModel
import com.example.pizzeriaapp.ui.viewmodel.PedidosViewModel
import com.example.pizzeriaapp.ui.viewmodel.RegistroViewModel
import com.example.pizzeriaapp.ui.viewmodel.RepartidoresViewModel
import com.example.pizzeriaapp.utilidades.debeSincronizar
import com.example.pizzeriaapp.utilidades.pedidoDesdeEnlace
import com.example.pizzeriaapp.utilidades.validarFormularioPedido
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

// Pruebas de integracion: repositorios reales y ViewModel reales trabajando juntos.
@OptIn(ExperimentalCoroutinesApi::class)
class IntegracionMvvmTest {

    @get:Rule
    val liveDataInmediato = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()
    private lateinit var datos: ContenedorDatos

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
        datos = ContenedorDatos()
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    private fun crearMain() = MainViewModel(datos.clientes, datos.pedidos) { datos.prepararDatos() }

    private fun crearRegistro() = RegistroViewModel(datos.clientes) { datos.prepararDatos() }

    private fun crearPedidos() =
        PedidosViewModel(datos.clientes, datos.pedidos, datos.productos, { datos.prepararDatos() })

    private fun crearRepartidores() =
        RepartidoresViewModel(datos.repartidores, datos.pedidos) { datos.prepararDatos() }

    @Test
    fun cargaInicialMuestraProgresoYResumen() = runTest(dispatcher) {
        val main = crearMain()
        assertTrue(main.carga.value!!.activa)

        advanceUntilIdle()

        assertFalse(main.carga.value!!.activa)
        assertTrue(main.resumen.value!!.contains("clientes registrados: 2"))
        assertTrue(main.resumen.value!!.contains("pedidos realizados: 2"))
    }

    @Test
    fun clienteRegistradoSeReflejaEnElResumen() = runTest(dispatcher) {
        val registro = crearRegistro()
        registro.cargar()
        advanceUntilIdle()

        registro.registrarCliente("Luis Soto", "luis@correo.cl", "56 322 111 2222")
        advanceUntilIdle()
        val main = crearMain()
        advanceUntilIdle()

        assertEquals(3, registro.listaClientes.value!!.size)
        assertTrue(main.resumen.value!!.contains("Luis Soto"))
    }

    @Test
    fun datosInvalidosYDuplicadosNoSeGuardan() = runTest(dispatcher) {
        val registro = crearRegistro()
        registro.cargar()
        advanceUntilIdle()

        registro.registrarCliente("", "correo-malo", "123")
        assertTrue(registro.aviso.value!!.esError)
        registro.registrarCliente("Ana Perez", "ana.perez@correo.cl", "56 322 111 2222")
        advanceUntilIdle()

        assertTrue(registro.aviso.value!!.esError)
        assertEquals(2, registro.listaClientes.value!!.size)
    }

    @Test
    fun formularioValidaCadaCampo() {
        val malo = validarFormularioPedido("Nadie", listOf("Ana Perez"), "0", "ab", 0)
        assertFalse(malo.valido)
        assertTrue(malo.cliente != null && malo.cantidad != null && malo.direccion != null && malo.productos != null)

        assertTrue(validarFormularioPedido("ana perez", listOf("Ana Perez"), "100", "Calle 1", 1).valido)
        assertFalse(validarFormularioPedido("Ana Perez", listOf("Ana Perez"), "101", "Calle 1", 1).valido)
    }

    @Test
    fun pedidoNuevoUsaCantidadYDireccion() = runTest(dispatcher) {
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()

        pedidos.crearPedido("Carlos Mora", "2", "Calle Uno 100", listOf("Margarita"))
        advanceUntilIdle()

        val nuevo = pedidos.estado.value!!.pedidos.last()
        assertEquals("P-003", nuevo.id)
        assertEquals("P-003", pedidos.creado.value)
        assertEquals("En preparaci\u00F3n", nuevo.estado)
        assertTrue(nuevo.detalle.contains("2 producto(s)"))
        assertTrue(nuevo.detalle.contains("Calle Uno 100"))
    }

    @Test
    fun pedidoInvalidoNoSeGuarda() = runTest(dispatcher) {
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()

        pedidos.crearPedido("Nadie", "1", "Calle Uno 100", listOf("Margarita"))
        advanceUntilIdle()

        assertTrue(pedidos.aviso.value!!.esError)
        assertEquals(2, pedidos.estado.value!!.pedidos.size)
    }

    @Test
    fun pedidoAvanzaHastaEntregadoYAsignaRepartidor() = runTest(dispatcher) {
        val pedidos = crearPedidos()
        val repartidores = crearRepartidores()
        pedidos.cargar()
        repartidores.cargar()
        advanceUntilIdle()

        pedidos.avanzar("P-001")
        pedidos.avanzar("P-002")
        advanceUntilIdle()

        assertEquals("En camino", pedidos.estado.value!!.pedidos.first().estado)
        // Cada repartidor queda con uno: se reparte la carga.
        assertEquals(listOf("En ruta (1)", "En ruta (1)"), repartidores.lista.value!!.map { it.estado })

        pedidos.avanzar("P-001")
        advanceUntilIdle()

        val entregado = pedidos.estado.value!!.pedidos.first()
        assertEquals("Entregado", entregado.estado)
        assertNull(entregado.accion)
        assertFalse(entregado.cancelable)
        assertEquals("Disponible", repartidores.lista.value!!.first().estado)
    }

    @Test
    fun pedidoCanceladoNoPuedeAvanzar() = runTest(dispatcher) {
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()

        pedidos.cancelar("P-001")
        advanceUntilIdle()
        pedidos.avanzar("P-001")
        advanceUntilIdle()

        assertTrue(pedidos.aviso.value!!.esError)
        assertEquals("Cancelado", pedidos.estado.value!!.pedidos.first().estado)
    }

    @Test
    fun textoParaCompartirIncluyeEstadoYEnlace() = runTest(dispatcher) {
        val pedidos = crearPedidos()
        pedidos.cargar()
        advanceUntilIdle()

        val texto = pedidos.textoParaCompartir("P-001")!!

        assertTrue(texto.contains("Ana Perez"))
        assertTrue(texto.contains("En preparaci\u00F3n"))
        assertTrue(texto.contains("pizzeria://pedido/P-001"))
    }

    @Test
    fun enlaceExternoDestacaElPedido() = runTest(dispatcher) {
        val pedidos = crearPedidos()
        pedidos.cargar()
        pedidos.abrirEnlace(pedidoDesdeEnlace("pizzeria://pedido/P-002"))
        advanceUntilIdle()

        assertTrue(pedidos.estado.value!!.pedidos.single { it.destacado }.id == "P-002")
    }

    @Test
    fun enlaceMalFormadoSeRechaza() {
        assertNull(pedidoDesdeEnlace("pizzeria://pedido/otro"))
        assertNull(pedidoDesdeEnlace("https://pedido/P-001"))
    }

    @Test
    fun sincronizaSoloAlConectarWifi() {
        assertTrue(debeSincronizar(habiaWifi = false, hayWifi = true))
        assertFalse(debeSincronizar(habiaWifi = true, hayWifi = true))
        assertFalse(debeSincronizar(habiaWifi = true, hayWifi = false))
    }

    @Test
    fun datosInicialesNoSeDuplican() = runTest(dispatcher) {
        datos.prepararDatos()
        datos.prepararDatos()

        assertEquals(2, datos.pedidos.obtenerActuales().size)
    }

    @Test
    fun catalogoMuestraProductosYPromociones() = runTest(dispatcher) {
        val consulta = ConsultaViewModel(datos.productos)

        consulta.cargar()
        advanceUntilIdle()

        assertEquals(5, consulta.productos.value!!.size)
        assertEquals(4, consulta.productos.value!!.count { it.promocion != null })
    }

    // Si el repositorio falla, el ViewModel avisa y apaga el progreso en vez de cerrar la app.
    @Test
    fun errorInesperadoSeInformaYApagaElProgreso() = runTest(dispatcher) {
        val roto = object : RepositorioProductos {
            override suspend fun obtenerTodos(): List<Producto> = throw IllegalStateException("Fallo de prueba")
            override suspend fun buscarPorNombres(nombres: Collection<String>): List<Producto> = listOf(Pizza("X", 1.0))
        }
        val consulta = ConsultaViewModel(roto)

        consulta.cargar()
        advanceUntilIdle()

        assertFalse(consulta.carga.value!!.activa)
        assertEquals("Fallo de prueba", consulta.aviso.value!!.texto)
    }
}
