package com.example.practica5

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MainScreen(viewModel: GameViewModel) {
    when {
        viewModel.mostrarHistorial -> HistorialScreen(viewModel)
        !viewModel.isGameActive -> ConfiguracionScreen(viewModel)
        else -> TableroScreen(viewModel)
    }
}

@Composable
fun ConfiguracionScreen(viewModel: GameViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Configurar Tablero", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(16.dp))

        Text("Renglones: ${viewModel.configRows} (4-15)")
        Slider(
            value = viewModel.configRows.toFloat(),
            onValueChange = { viewModel.configRows = it.toInt() },
            valueRange = 4f..15f
        )

        Text("Columnas: ${viewModel.configCols} (10-12)")
        Slider(
            value = viewModel.configCols.toFloat(),
            onValueChange = { viewModel.configCols = it.toInt() },
            valueRange = 10f..12f
        )

        Button(onClick = { viewModel.iniciarJuego() }) {
            Text("Iniciar Juego")
        }

        OutlinedButton(
            onClick = { viewModel.mostrarHistorial = true },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 8.dp)
        ) {
            Text("Ver Historial")
        }
    }
}

@Composable
fun TableroScreen(viewModel: GameViewModel) {
    Column(modifier = Modifier
        .fillMaxSize()
        .systemBarsPadding()
        .padding(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Concordancias realizadas: ${viewModel.matchesEncontrados}")
            Text("Pendientes: ${viewModel.matchesPendientes}")
        }

        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = { viewModel.deshacer() }) { Text("Deshacer") }
            Button(onClick = { viewModel.darPista() }) { Text("Pista") }
        }

        Box(modifier = Modifier.weight(1f)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(viewModel.configCols),
                modifier = Modifier.fillMaxSize()
            ) {
                items(viewModel.tableroUi) { casilla ->
                    val isSelected = viewModel.seleccionActual == casilla.id

                    Box(
                        modifier = Modifier
                            .padding(2.dp)
                            .aspectRatio(1f)
                            .background(if (isSelected) Color.Cyan else Color.LightGray)
                            .clickable(enabled = !casilla.estaTachada) {
                                viewModel.seleccionarCasilla(casilla.id)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = casilla.valor.toString(),
                            color = if (casilla.estaTachada) Color.Transparent else Color.Black,
                            fontSize = 18.sp,
                            textDecoration = if (casilla.estaTachada) TextDecoration.LineThrough else null
                        )
                    }
                }
            }
        }

        if (viewModel.gameOver) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("¡JUEGO TERMINADO!", color = Color.Red, fontSize = 20.sp)
                Button(
                    onClick = { viewModel.volverAlInicio() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ir al Pantalla de Inicio")
                }
            }
        }
    }
}

@Composable
fun HistorialScreen(viewModel: GameViewModel) {
    val partidas by viewModel.historial.collectAsState()
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Historial de Partidas", fontSize = 24.sp)
            Button(onClick = { viewModel.mostrarHistorial = false }) {
                Text("Volver")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (partidas.isEmpty()) {
            Text("Aún no hay partidas registradas.", modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            LazyColumn {
                items(partidas) { partida ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Fecha: ${sdf.format(Date(partida.timestamp))}", fontSize = 14.sp)
                            Text("Concordancias: ${partida.matchesRealizados}", fontSize = 16.sp)
                            Text("Tamaño: ${partida.renglones}x${partida.columnas}", fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}