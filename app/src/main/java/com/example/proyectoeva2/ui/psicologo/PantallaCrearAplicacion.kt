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
import com.example.proyectoeva2.model.Estudiante
import com.example.proyectoeva2.model.Instrumento
import com.example.proyectoeva2.network.CrearAplicacionRequest
import com.example.proyectoeva2.network.RetrofitClient
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCrearAplicacion(
    onVolver: () -> Unit
) {
    var estudiantes by remember { mutableStateOf<List<Estudiante>>(emptyList()) }
    var instrumentos by remember { mutableStateOf<List<Instrumento>>(emptyList()) }
    var cargandoDatos by remember { mutableStateOf(true) }

    var estudianteSeleccionado by remember { mutableStateOf<Estudiante?>(null) }
    var instrumentoSeleccionado by remember { mutableStateOf<Instrumento?>(null) }
    var expEstudiante by remember { mutableStateOf(false) }
    var expInstrumento by remember { mutableStateOf(false) }

    var codigoGenerado by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            estudiantes = RetrofitClient.api.obtenerEstudiantes()
            instrumentos = RetrofitClient.api.obtenerInstrumentos()
        } catch (e: Exception) {
            mensajeError = "Error al cargar listas desde el servidor"
        } finally {
            cargandoDatos = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Asignar Evaluación PIE", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        if (cargandoDatos) {
            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            // Selector Estudiante Ficticio
            ExposedDropdownMenuBox(
                expanded = expEstudiante,
                onExpandedChange = { expEstudiante = !expEstudiante }
            ) {
                OutlinedTextField(
                    value = estudianteSeleccionado?.let { "${it.nombreFicticio} (${it.curso})" } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Seleccionar Estudiante Ficticio") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expEstudiante) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expEstudiante,
                    onDismissRequest = { expEstudiante = false }
                ) {
                    estudiantes.forEach { est ->
                        DropdownMenuItem(
                            text = { Text("${est.nombreFicticio} - ${est.curso}") },
                            onClick = {
                                estudianteSeleccionado = est
                                expEstudiante = false
                            }
                        )
                    }
                }
            }

            // Selector Instrumento Disponible
            ExposedDropdownMenuBox(
                expanded = expInstrumento,
                onExpandedChange = { expInstrumento = !expInstrumento }
            ) {
                OutlinedTextField(
                    value = instrumentoSeleccionado?.titulo ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Seleccionar Instrumento Disponible") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expInstrumento) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expInstrumento,
                    onDismissRequest = { expInstrumento = false }
                ) {
                    instrumentos.forEach { inst ->
                        DropdownMenuItem(
                            text = { Text(inst.titulo) },
                            onClick = {
                                instrumentoSeleccionado = inst
                                expInstrumento = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val est = estudianteSeleccionado
                    val inst = instrumentoSeleccionado
                    if (est == null || inst == null) {
                        mensajeError = "Selecciona un estudiante y un instrumento."
                        return@Button
                    }
                    mensajeError = ""
                    scope.launch {
                        guardando = true
                        try {
                            val nuevoCodigo = UUID.randomUUID().toString().substring(0, 6).uppercase()
                            val fechaActual = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                            val response = RetrofitClient.api.crearAplicacion(
                                CrearAplicacionRequest(
                                    idEstudiante = est.id,
                                    idInstrumento = inst.id,
                                    codigoAcceso = nuevoCodigo,
                                    fechaInicio = fechaActual
                                )
                            )
                            if (response.isSuccessful) {
                                codigoGenerado = response.body()?.codigoAcceso ?: nuevoCodigo
                            } else {
                                mensajeError = "No se pudo registrar la aplicación en MySQL"
                            }
                        } catch (e: Exception) {
                            mensajeError = "Error de red al generar código"
                        } finally {
                            guardando = false
                        }
                    }
                },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Generar Código Temporal de Acceso")
            }
        }

        if (mensajeError.isNotEmpty()) {
            Text(mensajeError, color = MaterialTheme.colorScheme.error)
        }

        if (codigoGenerado.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Código Temporal Generado:", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(codigoGenerado, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Entregue este código al estudiante para iniciar la actividad.", fontSize = 12.sp)
                }
            }
        }
    }
}