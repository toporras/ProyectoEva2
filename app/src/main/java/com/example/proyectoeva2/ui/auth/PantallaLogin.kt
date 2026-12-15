package com.example.proyectoeva2.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectoeva2.network.LoginRequest
import com.example.proyectoeva2.network.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun PantallaLogin(
    onLoginPsicologoExitoso: () -> Unit,
    onIrAEstudiante: () -> Unit
) {
    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var errorMensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("MPAZ PsicoEvalúa", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Escuela Escritora Marcela Paz", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it },
            label = { Text("Usuario Psicólogo PIE") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMensaje.isNotEmpty()) {
            Text(errorMensaje, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                errorMensaje = ""
                scope.launch {
                    cargando = true
                    try {
                        val response = RetrofitClient.api.loginPsicologo(
                            LoginRequest(usuario.trim(), clave.trim())
                        )
                        if (response.isSuccessful && response.body()?.autenticado == true) {
                            onLoginPsicologoExitoso()
                        } else {
                            errorMensaje = "Credenciales de Psicólogo PIE incorrectas"
                        }
                    } catch (e: Exception) {
                        errorMensaje = "Sin conexión con el servidor (192.168.1.84:8080)"
                    } finally {
                        cargando = false
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (cargando) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Text("Ingresar como Psicólogo PIE")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onIrAEstudiante,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Ingresar con Código Temporal (Alumno)")
        }
    }
}