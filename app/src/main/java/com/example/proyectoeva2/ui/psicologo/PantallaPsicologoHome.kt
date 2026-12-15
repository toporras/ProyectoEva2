package com.example.proyectoeva2.ui.psicologo

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectoeva2.ui.animaciones.Aparecer

@Composable
fun PantallaPsicologoHome(
    onNavegarACrear: () -> Unit,
    onNavegarAHistorial: () -> Unit,
    onNavegarACatalogo: () -> Unit,
    onNavegarAAgregarEstudiante: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Aparecer(retrasoMs = 0) {
            Text("Panel del Psicólogo PIE", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Cada botón aparece 100 ms después del anterior
        Aparecer(retrasoMs = 100, modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onNavegarACrear, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Asignar Nueva Aplicación (Generar Código)")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Aparecer(retrasoMs = 200, modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onNavegarAHistorial, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Ver Historial y Trazabilidad de Estados")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Aparecer(retrasoMs = 300, modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onNavegarACatalogo, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Consultar Catálogo de Instrumentos")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Aparecer(retrasoMs = 400, modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onNavegarAAgregarEstudiante, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Registrar Nuevo Estudiante Ficticio")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Aparecer(retrasoMs = 500, modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onCerrarSesion,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Cerrar Sesión")
            }
        }
    }
}
