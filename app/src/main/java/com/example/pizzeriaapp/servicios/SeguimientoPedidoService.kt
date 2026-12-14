package com.example.pizzeriaapp.servicios

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.PizzeriaApplication
import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.model.Pedido
import com.example.pizzeriaapp.datos.model.avisoParaCliente
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Servicio en primer plano: avisa al cliente cuando el pedido sale y cuando llega,
// aunque la aplicacion este en segundo plano. La entrega se simula con una espera.
class SeguimientoPedidoService : Service() {

    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val tareas = mutableMapOf<String, Job>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val fija = Notificaciones.seguimiento(this)
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(ID_SEGUIMIENTO, fija, ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE)
        } else {
            startForeground(ID_SEGUIMIENTO, fija)
        }

        val id = intent?.getStringExtra(EXTRA_PEDIDO)
        if (id == null) {
            terminarSiNoHayTareas()
            return START_NOT_STICKY
        }
        // Un cambio nuevo del mismo pedido reemplaza la tarea anterior.
        tareas.remove(id)?.cancel()
        tareas[id] = alcance.launch {
            seguirPedido(id)
            tareas.remove(id)
            terminarSiNoHayTareas()
        }
        return START_NOT_STICKY
    }

    private suspend fun seguirPedido(id: String) {
        val pedidos = (application as PizzeriaApplication).contenedor.pedidos
        var pedido = pedidos.buscar(id) ?: return
        avisar(pedido)
        if (pedido.estado != EstadoPedido.EN_CAMINO) return

        delay(DURACION_REPARTO_MS)
        // Durante la espera pudo cancelarse o marcarse como entregado.
        pedido = pedidos.buscar(id) ?: return
        if (pedido.estado == EstadoPedido.EN_CAMINO) avisar(pedidos.avanzar(id))
    }

    private fun avisar(pedido: Pedido) {
        val texto = avisoParaCliente(pedido) ?: return
        Notificaciones.avisar(this, pedido.id.hashCode(), "Pedido ${pedido.estado.etiqueta.lowercase()}", texto, pedido.id)
    }

    private fun terminarSiNoHayTareas() {
        if (tareas.isEmpty()) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    // Android limita la duracion de un servicio corto: al cumplirse hay que detenerlo.
    override fun onTimeout(startId: Int) {
        stopSelf()
    }

    override fun onDestroy() {
        alcance.cancel()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_PEDIDO = "pedido"
        private const val ID_SEGUIMIENTO = 1
        const val DURACION_REPARTO_MS = 20_000L

        fun seguir(context: Context, id: String) {
            val intent = Intent(context, SeguimientoPedidoService::class.java).putExtra(EXTRA_PEDIDO, id)
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
