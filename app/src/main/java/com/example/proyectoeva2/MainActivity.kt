package com.example.proyectoeva2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyectoeva2.ui.auth.PantallaLogin
import com.example.proyectoeva2.ui.estudiante.*
import com.example.proyectoeva2.ui.psicologo.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {
                    // 1. Pantalla de Inicio de Sesión
                    composable("login") {
                        PantallaLogin(
                            onLoginPsicologoExitoso = {
                                navController.navigate("home_psicologo") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onIrAEstudiante = {
                                navController.navigate("ingreso_estudiante")
                            }
                        )
                    }

                    // 2. Panel Principal Psicólogo PIE
                    composable("home_psicologo") {
                        BackHandler(enabled = true) {}
                        PantallaPsicologoHome(
                            onNavegarACrear = { navController.navigate("crear_aplicacion") },
                            onNavegarAHistorial = { navController.navigate("historial") },
                            onNavegarACatalogo = { navController.navigate("catalogo") },
                            onNavegarAAgregarEstudiante = { navController.navigate("agregar_estudiante") },
                            onCerrarSesion = {
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    // 3. Asignación de Evaluación y Generación de Código
                    composable("crear_aplicacion") {
                        PantallaCrearAplicacion(
                            onVolver = { navController.popBackStack() }
                        )
                    }

                    // 4. Registro de Estudiantes Ficticios
                    composable("agregar_estudiante") {
                        PantallaAgregarEstudiante(
                            onVolver = { navController.popBackStack() }
                        )
                    }

                    // 5. Historial de Aplicaciones con Filtro
                    composable("historial") {
                        PantallaHistorial(
                            onVolver = { navController.popBackStack() },
                            onSeleccionarAplicacion = { idApp ->
                                navController.navigate("detalle_resultado/$idApp")
                            }
                        )
                    }

                    // 6. Revisión y Análisis de Resultados
                    composable(
                        route = "detalle_resultado/{idAplicacion}",
                        arguments = listOf(navArgument("idAplicacion") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val idApp = backStackEntry.arguments?.getInt("idAplicacion") ?: -1
                        PantallaDetalleResultado(
                            idAplicacion = idApp,
                            onVolver = { navController.popBackStack() },
                            onGuardado = { navController.popBackStack() }
                        )
                    }

                    // 7. Catálogo de Materiales PIE
                    composable("catalogo") {
                        PantallaCatalogo(
                            onVolver = { navController.popBackStack() },
                            onCrearMaterial = {
                                navController.navigate("gestion_material/-1")
                            },
                            onEditarMaterial = { idInst ->
                                navController.navigate("gestion_material/$idInst")
                            }
                        )
                    }

                    // 8. Formulario Creación y Edición de Instrumentos y Preguntas
                    composable(
                        route = "gestion_material/{idInstrumento}",
                        arguments = listOf(navArgument("idInstrumento") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val idInst = backStackEntry.arguments?.getInt("idInstrumento") ?: -1
                        PantallaGestionMateriales(
                            idInstrumentoInicial = idInst,
                            onVolver = { navController.popBackStack() }
                        )
                    }

                    // 9. Ingreso Alumno con Código Temporal
                    composable("ingreso_estudiante") {
                        PantallaEstudianteIngreso(
                            onVolver = { navController.popBackStack() },
                            onCodigoValido = { idApp, idInst ->
                                navController.navigate("instrucciones_estudiante/$idApp/$idInst") {
                                    popUpTo("ingreso_estudiante") { inclusive = true }
                                }
                            }
                        )
                    }

                    // 10. Instrucciones Previas del Instrumento
                    composable(
                        route = "instrucciones_estudiante/{idAplicacion}/{idInstrumento}",
                        arguments = listOf(
                            navArgument("idAplicacion") { type = NavType.IntType },
                            navArgument("idInstrumento") { type = NavType.IntType }
                        )
                    ) { backStackEntry ->
                        val idApp = backStackEntry.arguments?.getInt("idAplicacion") ?: -1
                        val idInst = backStackEntry.arguments?.getInt("idInstrumento") ?: -1
                        PantallaInstruccionesEstudiante(
                            idInstrumento = idInst,
                            onComenzar = {
                                navController.navigate("responder_instrumento/$idApp/$idInst") {
                                    popUpTo("instrucciones_estudiante/{idAplicacion}/{idInstrumento}") { inclusive = true }
                                }
                            }
                        )
                    }

                    // 11. Cuestionario Supervisado
                    composable(
                        route = "responder_instrumento/{idAplicacion}/{idInstrumento}",
                        arguments = listOf(
                            navArgument("idAplicacion") { type = NavType.IntType },
                            navArgument("idInstrumento") { type = NavType.IntType }
                        )
                    ) { backStackEntry ->
                        val idApp = backStackEntry.arguments?.getInt("idAplicacion") ?: -1
                        val idInst = backStackEntry.arguments?.getInt("idInstrumento") ?: -1
                        PantallaResponderInstrumento(
                            idAplicacion = idApp,
                            idInstrumento = idInst,
                            onFinalizado = {
                                navController.navigate("confirmacion_estudiante") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    // 12. Confirmación Segura de Envío (Sin revelar resultados ni puntajes)
                    composable("confirmacion_estudiante") {
                        PantallaConfirmacionEstudiante(
                            onFinalizar = {
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}