package com.example.proyectoeva2.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.proyectoeva2.model.*

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "psicoevalua.db"
        private const val DATABASE_VERSION = 3
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsuarios = """
            CREATE TABLE usuarios (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                usuario TEXT UNIQUE NOT NULL,
                clave TEXT NOT NULL,
                nombre_profesional TEXT NOT NULL
            )
        """.trimIndent()

        val createEstudiantes = """
            CREATE TABLE estudiantes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre_ficticio TEXT NOT NULL,
                curso TEXT NOT NULL
            )
        """.trimIndent()

        val createInstrumentos = """
            CREATE TABLE instrumentos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                titulo TEXT NOT NULL,
                descripcion TEXT NOT NULL,
                rango_edad TEXT NOT NULL,
                tiempo_estimado INTEGER NOT NULL,
                estado_instrumento TEXT NOT NULL
            )
        """.trimIndent()

        val createPreguntas = """
            CREATE TABLE preguntas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_instrumento INTEGER NOT NULL,
                texto_pregunta TEXT NOT NULL,
                opciones TEXT NOT NULL,
                valor_puntos TEXT NOT NULL,
                FOREIGN KEY(id_instrumento) REFERENCES instrumentos(id)
            )
        """.trimIndent()

        val createAplicaciones = """
            CREATE TABLE aplicaciones (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_estudiante INTEGER NOT NULL,
                id_instrumento INTEGER NOT NULL,
                codigo_acceso TEXT UNIQUE NOT NULL,
                estado TEXT NOT NULL,
                fecha_inicio TEXT NOT NULL,
                fecha_fin TEXT,
                puntaje_total INTEGER,
                observacion_profesional TEXT,
                usuario_profesional TEXT NOT NULL,
                fecha_modificacion TEXT,
                FOREIGN KEY(id_estudiante) REFERENCES estudiantes(id),
                FOREIGN KEY(id_instrumento) REFERENCES instrumentos(id)
            )
        """.trimIndent()

        val createRespuestas = """
            CREATE TABLE respuestas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_aplicacion INTEGER NOT NULL,
                id_pregunta INTEGER NOT NULL,
                valor TEXT NOT NULL,
                FOREIGN KEY(id_aplicacion) REFERENCES aplicaciones(id),
                FOREIGN KEY(id_pregunta) REFERENCES preguntas(id)
            )
        """.trimIndent()

        db.execSQL(createUsuarios)
        db.execSQL(createEstudiantes)
        db.execSQL(createInstrumentos)
        db.execSQL(createPreguntas)
        db.execSQL(createAplicaciones)
        db.execSQL(createRespuestas)

        insertarDatosSemilla(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS respuestas")
        db.execSQL("DROP TABLE IF EXISTS aplicaciones")
        db.execSQL("DROP TABLE IF EXISTS preguntas")
        db.execSQL("DROP TABLE IF EXISTS instrumentos")
        db.execSQL("DROP TABLE IF EXISTS estudiantes")
        db.execSQL("DROP TABLE IF EXISTS usuarios")
        onCreate(db)
    }

    private fun insertarDatosSemilla(db: SQLiteDatabase) {
        // Usuario Psicólogo PIE autorizado
        db.execSQL("INSERT INTO usuarios (usuario, clave, nombre_profesional) VALUES ('admin', '1234', 'Psicólogo PIE')")

        // Estudiantes Ficticios
        db.execSQL("INSERT INTO estudiantes (nombre_ficticio, curso) VALUES ('Estudiante Ficticio A', '5° Básico')")
        db.execSQL("INSERT INTO estudiantes (nombre_ficticio, curso) VALUES ('Estudiante Ficticio B', '6° Básico')")

        // Instrumento Simulado Inicial
        db.execSQL("INSERT INTO instrumentos (titulo, descripcion, rango_edad, tiempo_estimado, estado_instrumento) VALUES ('Cuestionario de Adaptación Escolar (Simulado)', 'Evaluación psicoeducativa no diagnóstica de hábitos y convivencia escolar.', '10-12 años', 15, 'Disponible')")

        // Preguntas Simulada Iniciales
        db.execSQL("INSERT INTO preguntas (id_instrumento, texto_pregunta, opciones, valor_puntos) VALUES (1, '¿Cómo te sientes al trabajar en grupo durante las clases?', 'Muy cómodo,Cómodo,A veces incómodo,Incómodo', '3,2,1,0')")
        db.execSQL("INSERT INTO preguntas (id_instrumento, texto_pregunta, opciones, valor_puntos) VALUES (1, '¿Pides ayuda a tus profesores cuando tienes dudas con las tareas?', 'Siempre,Casi siempre,Rara vez,Nunca', '3,2,1,0')")
    }

    // --- AUTENTICACIÓN PSICÓLOGO ---

    fun validarLoginPsicologo(usuario: String, clave: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT id FROM usuarios WHERE usuario = ? AND clave = ?",
            arrayOf(usuario.trim(), clave.trim())
        )
        val valido = cursor.moveToFirst()
        cursor.close()
        return valido
    }

    // --- MÓDULO ESTUDIANTES ---

    fun obtenerEstudiantes(): List<Estudiante> {
        val lista = mutableListOf<Estudiante>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM estudiantes", null)
        while (cursor.moveToNext()) {
            lista.add(
                Estudiante(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    nombreFicticio = cursor.getString(cursor.getColumnIndexOrThrow("nombre_ficticio")),
                    curso = cursor.getString(cursor.getColumnIndexOrThrow("curso"))
                )
            )
        }
        cursor.close()
        return lista
    }

    fun agregarEstudiante(nombre: String, curso: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("nombre_ficticio", nombre)
            put("curso", curso)
        }
        return db.insert("estudiantes", null, values)
    }

    // --- MÓDULO CRUD INSTRUMENTOS (MATERIALES) ---

    // Solo los disponibles (para asignar a alumnos)
    fun obtenerInstrumentos(): List<Instrumento> {
        val lista = mutableListOf<Instrumento>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM instrumentos WHERE estado_instrumento = 'Disponible'", null)
        while (cursor.moveToNext()) {
            lista.add(mapearInstrumento(cursor))
        }
        cursor.close()
        return lista
    }

    // Todos los instrumentos (para gestión y edición del psicólogo)
    fun obtenerTodosLosInstrumentos(): List<Instrumento> {
        val lista = mutableListOf<Instrumento>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM instrumentos ORDER BY id DESC", null)
        while (cursor.moveToNext()) {
            lista.add(mapearInstrumento(cursor))
        }
        cursor.close()
        return lista
    }

    fun obtenerInstrumentoPorId(id: Int): Instrumento? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM instrumentos WHERE id = ?", arrayOf(id.toString()))
        var inst: Instrumento? = null
        if (cursor.moveToFirst()) {
            inst = mapearInstrumento(cursor)
        }
        cursor.close()
        return inst
    }

    fun insertarInstrumento(
        titulo: String,
        descripcion: String,
        rangoEdad: String,
        tiempoEstimado: Int,
        estado: String
    ): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("titulo", titulo)
            put("descripcion", descripcion)
            put("rango_edad", rangoEdad)
            put("tiempo_estimado", tiempoEstimado)
            put("estado_instrumento", estado)
        }
        return db.insert("instrumentos", null, values)
    }

    fun actualizarInstrumento(
        id: Int,
        titulo: String,
        descripcion: String,
        rangoEdad: String,
        tiempoEstimado: Int,
        estado: String
    ): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("titulo", titulo)
            put("descripcion", descripcion)
            put("rango_edad", rangoEdad)
            put("tiempo_estimado", tiempoEstimado)
            put("estado_instrumento", estado)
        }
        return db.update("instrumentos", values, "id = ?", arrayOf(id.toString())) > 0
    }

    private fun mapearInstrumento(cursor: android.database.Cursor): Instrumento {
        return Instrumento(
            id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
            titulo = cursor.getString(cursor.getColumnIndexOrThrow("titulo")),
            descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
            rangoEdad = cursor.getString(cursor.getColumnIndexOrThrow("rango_edad")),
            tiempoEstimado = cursor.getInt(cursor.getColumnIndexOrThrow("tiempo_estimado")),
            estadoInstrumento = cursor.getString(cursor.getColumnIndexOrThrow("estado_instrumento"))
        )
    }

    // --- MÓDULO CRUD PREGUNTAS ---

    fun obtenerPreguntasPorInstrumento(idInstrumento: Int): List<Pregunta> {
        val lista = mutableListOf<Pregunta>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM preguntas WHERE id_instrumento = ?", arrayOf(idInstrumento.toString()))
        while (cursor.moveToNext()) {
            val opcionesList = cursor.getString(cursor.getColumnIndexOrThrow("opciones"))
                .split(",").map { it.trim() }
            val puntosList = cursor.getString(cursor.getColumnIndexOrThrow("valor_puntos"))
                .split(",").map { it.trim().toIntOrNull() ?: 0 }

            lista.add(
                Pregunta(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    idInstrumento = cursor.getInt(cursor.getColumnIndexOrThrow("id_instrumento")),
                    textoPregunta = cursor.getString(cursor.getColumnIndexOrThrow("texto_pregunta")),
                    opciones = opcionesList,
                    valorPuntos = puntosList
                )
            )
        }
        cursor.close()
        return lista
    }

    fun insertarPregunta(
        idInstrumento: Int,
        textoPregunta: String,
        opciones: String,
        valorPuntos: String
    ): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id_instrumento", idInstrumento)
            put("texto_pregunta", textoPregunta)
            put("opciones", opciones)
            put("valor_puntos", valorPuntos)
        }
        return db.insert("preguntas", null, values)
    }

    fun actualizarPregunta(
        id: Int,
        textoPregunta: String,
        opciones: String,
        valorPuntos: String
    ): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("texto_pregunta", textoPregunta)
            put("opciones", opciones)
            put("valor_puntos", valorPuntos)
        }
        return db.update("preguntas", values, "id = ?", arrayOf(id.toString())) > 0
    }

    fun eliminarPregunta(id: Int): Boolean {
        val db = writableDatabase
        return db.delete("preguntas", "id = ?", arrayOf(id.toString())) > 0
    }

    // --- MÓDULO APLICACIONES Y CÓDIGOS DE ACCESO ---

    fun crearAplicacion(idEstudiante: Int, idInstrumento: Int, codigo: String, fecha: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id_estudiante", idEstudiante)
            put("id_instrumento", idInstrumento)
            put("codigo_acceso", codigo)
            put("estado", "Pendiente")
            put("fecha_inicio", fecha)
            put("usuario_profesional", "Psicólogo PIE")
        }
        return db.insert("aplicaciones", null, values)
    }

    fun validarEIniciarCodigoEstudiante(codigo: String, fechaEnDesarrollo: String): Aplicacion? {
        val db = writableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM aplicaciones WHERE codigo_acceso = ? AND estado = 'Pendiente'",
            arrayOf(codigo)
        )
        var aplicacion: Aplicacion? = null
        if (cursor.moveToFirst()) {
            val idApp = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            aplicacion = Aplicacion(
                id = idApp,
                idEstudiante = cursor.getInt(cursor.getColumnIndexOrThrow("id_estudiante")),
                idInstrumento = cursor.getInt(cursor.getColumnIndexOrThrow("id_instrumento")),
                codigoAcceso = cursor.getString(cursor.getColumnIndexOrThrow("codigo_acceso")),
                estado = "En desarrollo",
                fechaInicio = cursor.getString(cursor.getColumnIndexOrThrow("fecha_inicio"))
            )
            val updateValues = ContentValues().apply { put("estado", "En desarrollo") }
            db.update("aplicaciones", updateValues, "id = ?", arrayOf(idApp.toString()))
        }
        cursor.close()
        return aplicacion
    }

    fun obtenerAplicaciones(): List<Aplicacion> {
        val lista = mutableListOf<Aplicacion>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM aplicaciones ORDER BY id DESC", null)
        while (cursor.moveToNext()) {
            lista.add(mapearAplicacion(cursor))
        }
        cursor.close()
        return lista
    }

    fun obtenerAplicacionesPorEstado(estado: String): List<Aplicacion> {
        if (estado == "Todas") return obtenerAplicaciones()
        val lista = mutableListOf<Aplicacion>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM aplicaciones WHERE estado = ? ORDER BY id DESC", arrayOf(estado))
        while (cursor.moveToNext()) {
            lista.add(mapearAplicacion(cursor))
        }
        cursor.close()
        return lista
    }

    private fun mapearAplicacion(cursor: android.database.Cursor): Aplicacion {
        return Aplicacion(
            id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
            idEstudiante = cursor.getInt(cursor.getColumnIndexOrThrow("id_estudiante")),
            idInstrumento = cursor.getInt(cursor.getColumnIndexOrThrow("id_instrumento")),
            codigoAcceso = cursor.getString(cursor.getColumnIndexOrThrow("codigo_acceso")),
            estado = cursor.getString(cursor.getColumnIndexOrThrow("estado")),
            fechaInicio = cursor.getString(cursor.getColumnIndexOrThrow("fecha_inicio")),
            fechaFin = cursor.getString(cursor.getColumnIndexOrThrow("fecha_fin")),
            puntajeTotal = if (!cursor.isNull(cursor.getColumnIndexOrThrow("puntaje_total"))) cursor.getInt(cursor.getColumnIndexOrThrow("puntaje_total")) else null,
            observacionProfesional = cursor.getString(cursor.getColumnIndexOrThrow("observacion_profesional")),
            usuarioProfesional = cursor.getString(cursor.getColumnIndexOrThrow("usuario_profesional")),
            fechaModificacion = cursor.getString(cursor.getColumnIndexOrThrow("fecha_modificacion"))
        )
    }

    // respuestas y calculos de puntos

    fun guardarRespuestasFinales(idAplicacion: Int, respuestas: List<Pair<Int, String>>, fechaFin: String): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            for (resp in respuestas) {
                val values = ContentValues().apply {
                    put("id_aplicacion", idAplicacion)
                    put("id_pregunta", resp.first)
                    put("valor", resp.second)
                }
                db.insert("respuestas", null, values)
            }
            val appValues = ContentValues().apply {
                put("estado", "Finalizada")
                put("fecha_fin", fechaFin)
            }
            db.update("aplicaciones", appValues, "id = ?", arrayOf(idAplicacion.toString()))
            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
        }
    }

    fun obtenerRespuestasPorAplicacion(idAplicacion: Int): List<Respuesta> {
        val lista = mutableListOf<Respuesta>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM respuestas WHERE id_aplicacion = ?", arrayOf(idAplicacion.toString()))
        while (cursor.moveToNext()) {
            lista.add(
                Respuesta(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    idAplicacion = cursor.getInt(cursor.getColumnIndexOrThrow("id_aplicacion")),
                    idPregunta = cursor.getInt(cursor.getColumnIndexOrThrow("id_pregunta")),
                    valor = cursor.getString(cursor.getColumnIndexOrThrow("valor"))
                )
            )
        }
        cursor.close()
        return lista
    }

    fun calcularPuntajeAutomatico(idAplicacion: Int): Int {
        val respuestas = obtenerRespuestasPorAplicacion(idAplicacion)
        val db = readableDatabase
        var total = 0

        for (resp in respuestas) {
            val cursor = db.rawQuery(
                "SELECT opciones, valor_puntos FROM preguntas WHERE id = ?",
                arrayOf(resp.idPregunta.toString())
            )
            if (cursor.moveToFirst()) {
                val opciones = cursor.getString(cursor.getColumnIndexOrThrow("opciones"))
                    .split(",").map { it.trim() }
                val puntos = cursor.getString(cursor.getColumnIndexOrThrow("valor_puntos"))
                    .split(",").map { it.trim().toIntOrNull() ?: 0 }

                val indice = opciones.indexOfFirst { it.equals(resp.valor.trim(), ignoreCase = true) }
                if (indice != -1 && indice < puntos.size) {
                    total += puntos[indice]
                }
            }
            cursor.close()
        }
        return total
    }

    fun guardarObservacionYPuntaje(idAplicacion: Int, puntaje: Int, observacion: String, fechaMod: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("puntaje_total", puntaje)
            put("observacion_profesional", observacion)
            put("estado", "Revisada")
            put("fecha_modificacion", fechaMod)
        }
        return db.update("aplicaciones", values, "id = ?", arrayOf(idAplicacion.toString())) > 0
    }
}