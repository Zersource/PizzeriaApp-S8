package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.pizzeriaapp.datos.model.descripcionPromocion
import com.example.pizzeriaapp.datos.repository.RepositorioProductos
import com.example.pizzeriaapp.utilidades.formatoPesos

// Consulta del catalogo de productos.
class ConsultaViewModel(private val repositorio: RepositorioProductos) : ViewModelConProgreso() {

    private val _productos = MutableLiveData<List<ProductoUi>>(emptyList())
    val productos: LiveData<List<ProductoUi>> = _productos

    fun cargar() {
        if (cargando) return
        ejecutarConProgreso(Pantalla.PRODUCTOS.mensajeCarga, pantallaCompleta = true) {
            _productos.value = repositorio.obtenerTodos().map {
                ProductoUi(
                    nombre = it.nombre,
                    detalle = "${it.categoria.etiqueta} - ${formatoPesos(it.precio)}",
                    promocion = descripcionPromocion(it)
                )
            }
        }
    }
}
