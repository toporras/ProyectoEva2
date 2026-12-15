package com.example.proyectoeva2.ui.psicologo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectoeva2.model.Aplicacion
import com.example.proyectoeva2.network.RetrofitClient

@Composable
fun PantallaHistorial(
    onVolver: () -> Unit,
    onSeleccionarAplicacion: (idAplicacion: Int) -> Unit
) {
    val estados = listOf("Todas", "Pendiente", "En desarrollo", "Finalizada", "Revisada")
    var estadoFiltro by remember { mutableStateOf("Todas") }
    var aplicaciones by remember { mutableStateOf<List<Aplicacion>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var errorMensaje by remember { mutableStateOf("") }

    LaunchedEffect(estadoFiltro) {
        cargando = true
        errorMensaje = ""
        try {
            aplicaciones = RetrofitClient.api.obtenerAplicaciones(estadoFiltro)
        } catch (e: Exception) {
            errorMensaje = "Error al cargar el historial desde MySQL"
        } finally {
            cargando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Historial de Evaluaciones PIE", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            estados.forEach { est ->
                FilterChip(
                    selected = (estadoFiltro == est),
                    onClick = { estadoFiltro = est },
                    label = { Text(est) }
                )
            }
        }

        when {
            cargando -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            errorMensaje.isNotEmpty() -> {
                Text(errorMensaje, color = MaterialTheme.colorScheme.error)
            }
            aplicaciones.isEmpty() -> {
                Text("No hay evaluaciones en el estado '$estadoFiltro'.")
            }
            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(aplicaciones) { app ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSeleccionarAplicacion(app.id) },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Código: ${app.codigoAcceso}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = app.estado,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Estudiante ID #${app.idEstudiante} | Instrumento ID #${app.idInstrumento}", fontSize = 13.sp)
                                Text("Asignada: ${app.fechaInicio}", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                if (app.puntajeTotal != null) {
                                    Text(
                                        "Puntaje Revisado: ${app.puntajeTotal} pts",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}