package com.example.proyectoeva2.ui.psicologo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectoeva2.model.Respuesta
import com.example.proyectoeva2.network.RetrofitClient
import com.example.proyectoeva2.network.RevisionRequest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PantallaDetalleResultado(
    idAplicacion: Int,
    onVolver: () -> Unit,
    onGuardado: () -> Unit
) {
    var respuestas by remember { mutableStateOf<List<Respuesta>>(emptyList()) }
    var puntajeText by remember { mutableStateOf("0") }
    var observacion by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(true) }
    var guardando by remember { mutableStateOf(false) }
    var errorMensaje by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    LaunchedEffect(idAplicacion) {
        try {
            val detalle = RetrofitClient.api.obtenerDetalleAplicacion(idAplicacion)
            respuestas = detalle.respuestas
            puntajeText = detalle.puntajeCalculado.toString()
        } catch (e: Exception) {
            errorMensaje = "Error al cargar el detalle de la evaluación"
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
            Text("Revisión y Análisis PIE", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        if (cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Text("Respuestas Registradas por el Alumno:", fontWeight = FontWeight.Bold)
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    if (respuestas.isEmpty()) {
                        Text("Aún no existen respuestas registradas para esta evaluación.")
                    } else {
                        respuestas.forEach { r ->
                            Text("Ítem #${r.idPregunta}: ${r.valor}")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = puntajeText,
                onValueChange = { puntajeText = it },
                label = { Text("Puntaje Automático Calculado") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = observacion,
                onValueChange = { observacion = it },
                label = { Text("Observación Profesional (No diagnóstica)") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                maxLines = 4
            )

            if (errorMensaje.isNotEmpty()) {
                Text(errorMensaje, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 6.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (observacion.isBlank()) {
                        errorMensaje = "Debes registrar una observación profesional antes de guardar."
                        return@Button
                    }
                    scope.launch {
                        guardando = true
                        errorMensaje = ""
                        try {
                            val pInt = puntajeText.toIntOrNull() ?: 0
                            val fechaMod = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                            val response = RetrofitClient.api.guardarRevision(
                                idAplicacion = idAplicacion,
                                request = RevisionRequest(
                                    puntajeTotal = pInt,
                                    observacionProfesional = observacion.trim(),
                                    fechaModificacion = fechaMod
                                )
                            )
                            if (response.isSuccessful) {
                                onGuardado()
                            } else {
                                errorMensaje = "No se pudo guardar la revisión en MySQL."
                            }
                        } catch (e: Exception) {
                            errorMensaje = "Error de conexión al guardar la revisión."
                        } finally {
                            guardando = false
                        }
                    }
                },
                enabled = respuestas.isNotEmpty() && !guardando,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Guardar Revisión Técnica")
            }
        }
    }
}