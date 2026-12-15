package com.example.proyectoeva2.ui.estudiante

import androidx.compose.foundation.layout.*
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
fun PantallaInstruccionesEstudiante(
    idInstrumento: Int,
    onComenzar: () -> Unit
) {
    var instrumento by remember { mutableStateOf<Instrumento?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var errorMensaje by remember { mutableStateOf("") }

    LaunchedEffect(idInstrumento) {
        try {
            instrumento = RetrofitClient.api.obtenerInstrumentoPorId(idInstrumento)
        } catch (e: Exception) {
            errorMensaje = "No se pudieron cargar las instrucciones desde el servidor."
        } finally {
            cargando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when {
            cargando -> CircularProgressIndicator()
            errorMensaje.isNotEmpty() -> Text(errorMensaje, color = MaterialTheme.colorScheme.error)
            instrumento != null -> {
                val inst = instrumento!!
                Text("Instrucciones de la Actividad", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(inst.titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(inst.descripcion, fontSize = 14.sp)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("Rango sugerido: ${inst.rangoEdad}", fontSize = 13.sp)
                        Text("Tiempo estimado: ${inst.tiempoEstimado} minutos", fontSize = 13.sp)
                        Text(
                            "Responde con calma todas las preguntas. Tus respuestas son confidenciales.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onComenzar,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Comenzar Cuestionario Supervisado")
                }
            }
        }
    }
}