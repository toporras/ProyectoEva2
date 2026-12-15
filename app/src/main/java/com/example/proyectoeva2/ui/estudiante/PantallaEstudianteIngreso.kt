package com.example.proyectoeva2.ui.estudiante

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
fun PantallaEstudianteIngreso(
    onVolver: () -> Unit,
    onCodigoValido: (idAplicacion: Int, idInstrumento: Int) -> Unit
) {
    var codigo by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var validando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text("Volver al inicio", fontSize = 14.sp)
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Ingreso Supervisado Alumno", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                "Ingresa el código de 6 caracteres entregado por el Psicólogo PIE",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = codigo,
                onValueChange = { codigo = it.uppercase() },
                label = { Text("Código Temporal (ej: A8X92K)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (mensajeError.isNotEmpty()) {
                Text(mensajeError, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val codigoLimpio = codigo.trim()
                    if (codigoLimpio.isEmpty()) {
                        mensajeError = "Ingresa tu código temporal."
                        return@Button
                    }
                    mensajeError = ""
                    scope.launch {
                        validando = true
                        try {
                            val response = RetrofitClient.api.validarCodigoEstudiante(codigoLimpio)
                            val app = response.body()
                            if (response.isSuccessful && app != null) {
                                onCodigoValido(app.id, app.idInstrumento)
                            } else {
                                mensajeError = "Código no válido o ya utilizado"
                            }
                        } catch (e: Exception) {
                            mensajeError = "Sin conexión con el servidor"
                        } finally {
                            validando = false
                        }
                    }
                },
                enabled = !validando,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (validando) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text("Ingresar a la Actividad")
                }
            }
        }
    }
}