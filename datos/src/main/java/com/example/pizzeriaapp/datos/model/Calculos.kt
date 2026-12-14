package com.example.pizzeriaapp.datos.model

import com.example.pizzeriaapp.utilidades.Fecha

// Calculo del total con descuentos e impuestos (logica de la semana 3).
// Los valores de descuento, IVA y fechas son de ejemplo: el caso no los entrega.

const val TASA_IVA = 0.19                 // IVA Chile, se suma sobre el total ya con descuento
const val UMBRAL_PIZZAS_DESCUENTO = 3     // descuento por volumen si hay MAS de 3 pizzas
const val DESCUENTO_VOLUMEN = 0.10
const val DESCUENTO_PROMOCION = 0.15      // descuento si el pedido cae en el periodo de promociones

val PERIODO_PROMOCION: ClosedRange<Fecha> = Fecha(2026, 11, 1)..Fecha(2026, 11, 30)

data class DesglosePedido(
    val subtotal: Double,
    val porcentajeVolumen: Double,
    val porcentajePromocion: Double,
    val descuento: Double,
    val impuestos: Double,
    val total: Double
)

fun calcularDesglose(productos: List<Producto>, fecha: Fecha): DesglosePedido {
    val subtotal = productos.sumOf { it.precio }
    val cantidadPizzas = productos.count { it.categoria == CategoriaProducto.PIZZA }

    val porcentajeVolumen = if (cantidadPizzas > UMBRAL_PIZZAS_DESCUENTO) DESCUENTO_VOLUMEN else 0.0
    val porcentajePromocion = if (fecha in PERIODO_PROMOCION) DESCUENTO_PROMOCION else 0.0

    val descuento = subtotal * (porcentajeVolumen + porcentajePromocion)
    val baseImponible = subtotal - descuento
    val impuestos = baseImponible * TASA_IVA
    return DesglosePedido(subtotal, porcentajeVolumen, porcentajePromocion, descuento, impuestos, baseImponible + impuestos)
}
