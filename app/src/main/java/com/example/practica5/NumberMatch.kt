package com.example.practica5

class NumberMatch(val rows: Int, val cols: Int) {

    val tablero: MutableList<Casilla> = mutableListOf()

    private val historialMovimientos = mutableListOf<Pair<Int, Int>>()

    var matchesEncontrados = 0
        private set

    init {
        generarTablero()
    }

    private fun generarTablero() {
        val totalCasillas = rows * cols
        for (i in 0 until totalCasillas) {
            // Genera números del 1 al 9
            tablero.add(Casilla(id = i, valor = (1..9).random()))
        }
    }

    fun obtenerMatchesPendientes(): Int {
        var pendientes = 0
        val disponibles = tablero.filter { !it.estaTachada }

        for (i in disponibles.indices) {
            for (j in i + 1 until disponibles.size) {
                if (disponibles[i] <= disponibles[j] && disponibles[i] >= disponibles[j]) { // usando compareTo == 0
                    pendientes++
                }
            }
        }
        return pendientes
    }

    fun intentarMatch(id1: Int, id2: Int): Boolean {
        val c1 = tablero.find { it.id == id1 } ?: return false
        val c2 = tablero.find { it.id == id2 } ?: return false

        if (c1.estaTachada || c2.estaTachada || c1.id == c2.id) return false

        if (c1.compareTo(c2) == 0) {
            c1.estaTachada = true
            c2.estaTachada = true
            matchesEncontrados++
            historialMovimientos.add(Pair(c1.id, c2.id))
            return true
        }
        return false
    }

    fun deshacerMovimiento() {
        if (historialMovimientos.isNotEmpty()) {
            val ultimoMovimiento = historialMovimientos.removeLast()
            tablero.find { it.id == ultimoMovimiento.first }?.estaTachada = false
            tablero.find { it.id == ultimoMovimiento.second }?.estaTachada = false
            matchesEncontrados--
        }
    }

    fun obtenerPista(): Pair<Casilla, Casilla>? {
        val noTachadas = tablero.filter { !it.estaTachada }
        for (i in 0 until noTachadas.size - 1) {
            if (noTachadas[i].compareTo(noTachadas[i+1]) == 0) {
                return Pair(noTachadas[i], noTachadas[i+1])
            }
        }
        return null
    }

    fun esFinDeJuego(): Boolean {
        return obtenerMatchesPendientes() == 0
    }
}