package com.example.proyectoeva2.ui.psicologo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectoeva2.model.Pregunta
import com.example.proyectoeva2.network.InstrumentoRequest
import com.example.proyectoeva2.network.PreguntaRequest
import com.example.proyectoeva2.network.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaGestionMateriales(
    idInstrumentoInicial: Int,
    onVolver: () -> Unit
) {
    var idInstrumentoActual by remember { mutableIntStateOf(idInstrumentoInicial) }
    var cargando by remember { mutableStateOf(idInstrumentoInicial > 0) }
    var guardando by remember { mutableStateOf(false) }

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var rangoEdad by remember { mutableStateOf("") }
    var tiempoEstimado by remember { mutableStateOf("15") }
    var estadoSeleccionado by remember { mutableStateOf("Disponible") }

    var estadoExpandido by remember { mutableStateOf(false) }
    val estadosDisponibles = listOf("Disponible", "No disponible", "Pendiente de autorización")

    var mensajeEstado by remember { mutableStateOf("") }
    var listaPreguntas by remember { mutableStateOf<List<Pregunta>>(emptyList()) }

    var mostrarDialogoPregunta by remember { mutableStateOf(false) }
    var preguntaEnEdicion by remember { mutableStateOf<Pregunta?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(idInstrumentoActual) {
        if (idInstrumentoActual > 0) {
            cargando = true
            try {
                val inst = RetrofitClient.api.obtenerInstrumentoPorId(idInstrumentoActual)
                titulo = inst.titulo
                descripcion = inst.descripcion
                rangoEdad = inst.rangoEdad
                tiempoEstimado = inst.tiempoEstimado.toString()
                estadoSeleccionado = inst.estadoInstrumento
                listaPreguntas = RetrofitClient.api.obtenerPreguntas(idInstrumentoActual)
            } catch (e: Exception) {
                mensajeEstado = "Error al cargar el material desde el servidor."
            } finally {
                cargando = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (idInstrumentoActual > 0) "Modificar Material PIE" else "Crear Nuevo Material PIE",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (cargando) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else {
            item {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título del Instrumento / Cuestionario") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción y finalidad") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = rangoEdad,
                        onValueChange = { rangoEdad = it },
                        label = { Text("Rango Edad (ej: 8-10 años)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tiempoEstimado,
                        onValueChange = { tiempoEstimado = it },
                        label = { Text("Tiempo (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.7f)
                    )
                }
            }

            item {
                ExposedDropdownMenuBox(
                    expanded = estadoExpandido,
                    onExpandedChange = { estadoExpandido = !estadoExpandido }
                ) {
                    OutlinedTextField(
                        value = estadoSeleccionado,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Estado del Instrumento") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = estadoExpandido) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = estadoExpandido,
                        onDismissRequest = { estadoExpandido = false }
                    ) {
                        estadosDisponibles.forEach { est ->
                            DropdownMenuItem(
                                text = { Text(est) },
                                onClick = {
                                    estadoSeleccionado = est
                                    estadoExpandido = false
                                }
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val tiempoInt = tiempoEstimado.toIntOrNull() ?: 15
                        if (titulo.isBlank() || descripcion.isBlank() || rangoEdad.isBlank()) {
                            mensajeEstado = "Completa título, descripción y rango de edad."
                            return@Button
                        }

                        scope.launch {
                            guardando = true
                            try {
                                val req = InstrumentoRequest(
                                    titulo = titulo.trim(),
                                    descripcion = descripcion.trim(),
                                    rangoEdad = rangoEdad.trim(),
                                    tiempoEstimado = tiempoInt,
                                    estadoInstrumento = estadoSeleccionado
                                )
                                if (idInstrumentoActual <= 0) {
                                    val resp = RetrofitClient.api.crearInstrumento(req)
                                    val creado = resp.body()
                                    if (resp.isSuccessful && creado != null) {
                                        idInstrumentoActual = creado.id
                                        mensajeEstado = "Material guardado en MySQL. Ya puedes agregar preguntas."
                                    } else {
                                        mensajeEstado = "No se pudo crear el material."
                                    }
                                } else {
                                    val resp = RetrofitClient.api.actualizarInstrumento(idInstrumentoActual, req)
                                    if (resp.isSuccessful) {
                                        mensajeEstado = "Cambios del material guardados en MySQL."
                                    } else {
                                        mensajeEstado = "No se pudo actualizar el material."
                                    }
                                }
                            } catch (e: Exception) {
                                mensajeEstado = "Error de conexión con el servidor."
                            } finally {
                                guardando = false
                            }
                        }
                    },
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(if (idInstrumentoActual > 0) "Guardar Cambios del Material" else "Crear Material")
                }

                if (mensajeEstado.isNotEmpty()) {
                    Text(
                        text = mensajeEstado,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            if (idInstrumentoActual > 0) {
                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Preguntas del Instrumento (${listaPreguntas.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        OutlinedButton(onClick = {
                            preguntaEnEdicion = null
                            mostrarDialogoPregunta = true
                        }) {
                            Text("+ Pregunta")
                        }
                    }
                }

                items(listaPreguntas) { pregunta ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pregunta.textoPregunta, fontWeight = FontWeight.Bold)
                                Text(
                                    "Opciones: ${pregunta.opciones.joinToString(", ")}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    "Puntajes: ${pregunta.valorPuntos.joinToString(", ")}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = {
                                preguntaEnEdicion = pregunta
                                mostrarDialogoPregunta = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar pregunta")
                            }
                            IconButton(onClick = {
                                scope.launch {
                                    try {
                                        RetrofitClient.api.eliminarPregunta(pregunta.id)
                                        listaPreguntas = RetrofitClient.api.obtenerPreguntas(idInstrumentoActual)
                                    } catch (e: Exception) {
                                        mensajeEstado = "Error al eliminar la pregunta."
                                    }
                                }
                            }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Eliminar pregunta",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoPregunta) {
        DialogoPreguntaRetrofit(
            preguntaInicial = preguntaEnEdicion,
            onDismiss = { mostrarDialogoPregunta = false },
            onGuardar = { texto, opcionesStr, puntosStr ->
                scope.launch {
                    try {
                        if (preguntaEnEdicion == null) {
                            RetrofitClient.api.crearPregunta(
                                PreguntaRequest(
                                    idInstrumento = idInstrumentoActual,
                                    textoPregunta = texto,
                                    opciones = opcionesStr,
                                    valorPuntos = puntosStr
                                )
                            )
                        } else {
                            RetrofitClient.api.actualizarPregunta(
                                id = preguntaEnEdicion!!.id,
                                request = PreguntaRequest(
                                    textoPregunta = texto,
                                    opciones = opcionesStr,
                                    valorPuntos = puntosStr
                                )
                            )
                        }
                        listaPreguntas = RetrofitClient.api.obtenerPreguntas(idInstrumentoActual)
                        mostrarDialogoPregunta = false
                    } catch (e: Exception) {
                        mensajeEstado = "Error al guardar la pregunta en MySQL."
                    }
                }
            }
        )
    }
}

@Composable
private fun DialogoPreguntaRetrofit(
    preguntaInicial: Pregunta?,
    onDismiss: () -> Unit,
    onGuardar: (texto: String, opciones: String, puntos: String) -> Unit
) {
    var texto by remember { mutableStateOf(preguntaInicial?.textoPregunta ?: "") }
    var opciones by remember { mutableStateOf(preguntaInicial?.opciones?.joinToString(",") ?: "Siempre,A veces,Nunca") }
    var puntos by remember { mutableStateOf(preguntaInicial?.valorPuntos?.joinToString(",") ?: "2,1,0") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (preguntaInicial == null) "Nueva Pregunta" else "Editar Pregunta") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    label = { Text("Enunciado de la pregunta") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = opciones,
                    onValueChange = { opciones = it },
                    label = { Text("Opciones separadas por coma") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = puntos,
                    onValueChange = { puntos = it },
                    label = { Text("Puntajes separados por coma (ej: 2,1,0)") },
                    modifier = Modifier.fillMaxWidth()
                )
                if (error.isNotEmpty()) {
                    Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val listaOps = opciones.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                val listaPts = puntos.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                if (texto.isBlank() || listaOps.size < 2) {
                    error = "Ingresa un enunciado y al menos 2 opciones."
                    return@Button
                }
                if (listaOps.size != listaPts.size) {
                    error = "La cantidad de puntajes debe coincidir con las opciones (${listaOps.size})."
                    return@Button
                }
                onGuardar(texto.trim(), listaOps.joinToString(","), listaPts.joinToString(","))
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}