package com.example.proyectoeva2.ui.psicologo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectoeva2.model.Instrumento
import com.example.proyectoeva2.network.RetrofitClient

@Composable
fun PantallaCatalogo(
    onVolver: () -> Unit,
    onCrearMaterial: () -> Unit,
    onEditarMaterial: (idInstrumento: Int) -> Unit
) {
    var instrumentos by remember { mutableStateOf<List<Instrumento>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var errorMensaje by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            instrumentos = RetrofitClient.api.obtenerInstrumentos(todos = true)
        } catch (e: Exception) {
            errorMensaje = "No se pudieron cargar los materiales desde MySQL"
        } finally {
            cargando = false
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onCrearMaterial) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Material")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Gestión de Materiales PIE", fontSize = 20.sp, fontWeight = FontWeight.Bold)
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
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(instrumentos) { inst ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(inst.titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(
                                            inst.descripcion,
                                            fontSize = 14.sp,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                        Text(
                                            "Edad: ${inst.rangoEdad} | Tiempo: ${inst.tiempoEstimado} min",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            "Estado: ${inst.estadoInstrumento}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    IconButton(onClick = { onEditarMaterial(inst.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Modificar Material",
                                            tint = MaterialTheme.colorScheme.primary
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
}