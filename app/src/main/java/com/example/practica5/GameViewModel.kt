package com.example.practica5

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

class GameViewModel(private val dao: GameScoreDao) : ViewModel() {

    var configRows by mutableStateOf(4)
    var configCols by mutableStateOf(10)
    var isGameActive by mutableStateOf(false)

    // Instancia del motor puro
    private var engine: NumberMatch? = null

    var tableroUi by mutableStateOf<List<Casilla>>(emptyList())
    var seleccionActual by mutableStateOf<Int?>(null)
    var matchesEncontrados by mutableStateOf(0)
    var matchesPendientes by mutableStateOf(0)
    var gameOver by mutableStateOf(false)

    val historial = dao.getAllScores().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    var mostrarHistorial by mutableStateOf(false)

    fun iniciarJuego() {
        engine = NumberMatch(configRows, configCols)
        isGameActive = true
        actualizarEstadoUi()
    }

    fun seleccionarCasilla(id: Int) {
        val motor = engine ?: return

        if (seleccionActual == null) {
            seleccionActual = id
        } else {
            val huboMatch = motor.intentarMatch(seleccionActual!!, id)
            seleccionActual = null

            actualizarEstadoUi()

            if (motor.esFinDeJuego()) {
                gameOver = true
                guardarPartida()
            }
        }
    }

    fun deshacer() {
        engine?.deshacerMovimiento()
        actualizarEstadoUi()
    }

    fun darPista() {
        val pista = engine?.obtenerPista()
        if (pista != null) {
            seleccionActual = pista.first.id
        }
    }

    private fun actualizarEstadoUi() {
        tableroUi = engine?.tablero?.toList() ?: emptyList()
        matchesEncontrados = engine?.matchesEncontrados ?: 0
        matchesPendientes = engine?.obtenerMatchesPendientes() ?: 0
    }

    private fun guardarPartida() {
        viewModelScope.launch {
            dao.insertScore(
                GameScore(
                    matchesRealizados = matchesEncontrados,
                    renglones = configRows,
                    columnas = configCols
                )
            )
        }
    }

    fun volverAlInicio() {
        isGameActive = false
        gameOver = false
        seleccionActual = null
    }
}