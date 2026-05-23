package com.example.practica5

data class Casilla(
    val id: Int,
    val valor: Int,
    var estaTachada: Boolean = false
) : Comparable<Casilla> {

    override fun compareTo(other: Casilla): Int {
        if (this.valor == other.valor || (this.valor + other.valor == 10)) {
            return 0
        }
        return this.valor.compareTo(other.valor)
    }
}