package com.example.proyectoeva2.ui.psicologo

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectoeva2.network.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun PantallaAgregarEstudiante(
    onVolver: () -> Unit
) {
    var nombreFicticio by remember { mutableStateOf("") }
    var curso by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Registrar Estudiante Ficticio", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedTextField(
            value = nombreFicticio,
            onValueChange = { nombreFicticio = it },
            label = { Text("Identificador o Nombre Ficticio") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = curso,
            onValueChange = { curso = it },
            label = { Text("Curso (ej: 6° Básico)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (nombreFicticio.isBlank() || curso.isBlank()) {
                    esError = true
                    mensaje = "Completa ambos campos antes de guardar."
                    return@Button
                }
                scope.launch {
                    guardando = true
                    try {
                        val response = RetrofitClient.api.crearEstudiante(
                            mapOf(
                                "nombreFicticio" to nombreFicticio.trim(),
                                "curso" to curso.trim()
                            )
                        )
                        if (response.isSuccessful) {
                            esError = false
                            mensaje = "Estudiante registrado correctamente en MySQL."
                            nombreFicticio = ""
                            curso = ""
                        } else {
                            esError = true
                            mensaje = "No se pudo registrar el estudiante."
                        }
                    } catch (e: Exception) {
                        esError = true
                        mensaje = "Error de conexión con el servidor."
                    } finally {
                        guardando = false
                    }
                }
            },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Guardar Estudiante")
        }

        if (mensaje.isNotEmpty()) {
            Text(
                text = mensaje,
                color = if (esError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
    }
}