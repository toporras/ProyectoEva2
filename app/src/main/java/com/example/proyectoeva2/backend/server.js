const express = require('express');
const cors = require('cors');
const crypto = require('crypto');
const pool = require('./db');
require('dotenv').config();

const app = express();
app.use(cors());
app.use(express.json());

// ==========================================
// 1. AUTENTICACIÓN PSICÓLOGO PIE
// ==========================================
app.post('/api/auth/login', async (req, res) => {
  const { usuario, clave } = req.body;
  if (!usuario || !clave) {
    return res.status(400).json({ mensaje: 'Usuario y clave requeridos' });
  }

  try {
    const [rows] = await pool.query(
      'SELECT id, usuario, nombre_profesional AS nombreProfesional FROM usuarios WHERE usuario = ? AND clave = ?',
      [usuario.trim(), clave.trim()]
    );

    if (rows.length === 0) {
      return res.status(401).json({ mensaje: 'Credenciales de Psicólogo PIE incorrectas' });
    }

    res.json({ autenticado: true, profesional: rows[0] });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// ==========================================
// 2. MÓDULO ESTUDIANTES FICTICIOS
// ==========================================
app.get('/api/estudiantes', async (req, res) => {
  try {
    const [rows] = await pool.query(
      'SELECT id, nombre_ficticio AS nombreFicticio, curso FROM estudiantes ORDER BY id ASC'
    );
    res.json(rows);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

app.post('/api/estudiantes', async (req, res) => {
  const nombreFicticio = req.body.nombreFicticio || req.body.nombre_ficticio;
  const { curso } = req.body;

  if (!nombreFicticio || !curso) {
    return res.status(400).json({ mensaje: 'Nombre ficticio y curso son obligatorios' });
  }

  try {
    const [result] = await pool.query(
      'INSERT INTO estudiantes (nombre_ficticio, curso) VALUES (?, ?)',
      [nombreFicticio.trim(), curso.trim()]
    );
    res.status(201).json({
      id: result.insertId,
      nombreFicticio: nombreFicticio.trim(),
      curso: curso.trim()
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// ==========================================
// 3. CRUD INSTRUMENTOS (MATERIALES PIE)
// ==========================================
// Usa ?todos=true para traer todos en gestión; sin parámetro trae solo 'Disponible'
app.get('/api/instrumentos', async (req, res) => {
  const incluirTodos = req.query.todos === 'true';
  const sql = incluirTodos
    ? `SELECT id, titulo, descripcion, rango_edad AS rangoEdad,
              tiempo_estimado AS tiempoEstimado, estado_instrumento AS estadoInstrumento
       FROM instrumentos ORDER BY id DESC`
    : `SELECT id, titulo, descripcion, rango_edad AS rangoEdad,
              tiempo_estimado AS tiempoEstimado, estado_instrumento AS estadoInstrumento
       FROM instrumentos WHERE estado_instrumento = 'Disponible' ORDER BY id DESC`;

  try {
    const [rows] = await pool.query(sql);
    res.json(rows);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

app.get('/api/instrumentos/:id', async (req, res) => {
  try {
    const [rows] = await pool.query(
      `SELECT id, titulo, descripcion, rango_edad AS rangoEdad,
              tiempo_estimado AS tiempoEstimado, estado_instrumento AS estadoInstrumento
       FROM instrumentos WHERE id = ?`,
      [req.params.id]
    );
    if (rows.length === 0) {
      return res.status(404).json({ mensaje: 'Instrumento no encontrado' });
    }
    res.json(rows[0]);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

app.post('/api/instrumentos', async (req, res) => {
  const { titulo, descripcion } = req.body;
  const rangoEdad = req.body.rangoEdad || req.body.rango_edad;
  const tiempoEstimado = req.body.tiempoEstimado ?? req.body.tiempo_estimado ?? 15;
  const estadoInstrumento = req.body.estadoInstrumento || req.body.estado_instrumento || 'Disponible';

  if (!titulo || !descripcion || !rangoEdad) {
    return res.status(400).json({ mensaje: 'Faltan campos obligatorios del instrumento' });
  }

  try {
    const [result] = await pool.query(
      `INSERT INTO instrumentos (titulo, descripcion, rango_edad, tiempo_estimado, estado_instrumento)
       VALUES (?, ?, ?, ?, ?)`,
      [titulo.trim(), descripcion.trim(), rangoEdad.trim(), Number(tiempoEstimado), estadoInstrumento]
    );
    res.status(201).json({
      id: result.insertId,
      titulo: titulo.trim(),
      descripcion: descripcion.trim(),
      rangoEdad: rangoEdad.trim(),
      tiempoEstimado: Number(tiempoEstimado),
      estadoInstrumento
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

app.put('/api/instrumentos/:id', async (req, res) => {
  const { titulo, descripcion } = req.body;
  const rangoEdad = req.body.rangoEdad || req.body.rango_edad;
  const tiempoEstimado = req.body.tiempoEstimado ?? req.body.tiempo_estimado ?? 15;
  const estadoInstrumento = req.body.estadoInstrumento || req.body.estado_instrumento || 'Disponible';

  try {
    const [result] = await pool.query(
      `UPDATE instrumentos
       SET titulo = ?, descripcion = ?, rango_edad = ?, tiempo_estimado = ?, estado_instrumento = ?
       WHERE id = ?`,
      [titulo.trim(), descripcion.trim(), rangoEdad.trim(), Number(tiempoEstimado), estadoInstrumento, req.params.id]
    );
    if (result.affectedRows === 0) {
      return res.status(404).json({ mensaje: 'Instrumento no encontrado' });
    }
    res.json({ actualizado: true });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// ==========================================
// 4. CRUD PREGUNTAS POR INSTRUMENTO
// ==========================================
app.get('/api/preguntas/instrumento/:idInstrumento', async (req, res) => {
  try {
    const [rows] = await pool.query(
      'SELECT id, id_instrumento, texto_pregunta, opciones, valor_puntos FROM preguntas WHERE id_instrumento = ? ORDER BY id ASC',
      [req.params.idInstrumento]
    );

    const preguntas = rows.map(row => ({
      id: row.id,
      idInstrumento: row.id_instrumento,
      textoPregunta: row.texto_pregunta,
      opciones: row.opciones.split(',').map(o => o.trim()),
      valorPuntos: row.valor_puntos.split(',').map(p => parseInt(p.trim(), 10) || 0)
    }));

    res.json(preguntas);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

app.post('/api/preguntas', async (req, res) => {
  const idInstrumento = req.body.idInstrumento || req.body.id_instrumento;
  const textoPregunta = req.body.textoPregunta || req.body.texto_pregunta;
  const opciones = Array.isArray(req.body.opciones) ? req.body.opciones.join(',') : req.body.opciones;
  const valorPuntos = Array.isArray(req.body.valorPuntos)
    ? req.body.valorPuntos.join(',')
    : (req.body.valorPuntos || req.body.valor_puntos);

  try {
    const [result] = await pool.query(
      'INSERT INTO preguntas (id_instrumento, texto_pregunta, opciones, valor_puntos) VALUES (?, ?, ?, ?)',
      [idInstrumento, textoPregunta.trim(), opciones, valorPuntos]
    );
    res.status(201).json({ id: result.insertId });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

app.put('/api/preguntas/:id', async (req, res) => {
  const textoPregunta = req.body.textoPregunta || req.body.texto_pregunta;
  const opciones = Array.isArray(req.body.opciones) ? req.body.opciones.join(',') : req.body.opciones;
  const valorPuntos = Array.isArray(req.body.valorPuntos)
    ? req.body.valorPuntos.join(',')
    : (req.body.valorPuntos || req.body.valor_puntos);

  try {
    const [result] = await pool.query(
      'UPDATE preguntas SET texto_pregunta = ?, opciones = ?, valor_puntos = ? WHERE id = ?',
      [textoPregunta.trim(), opciones, valorPuntos, req.params.id]
    );
    if (result.affectedRows === 0) {
      return res.status(404).json({ mensaje: 'Pregunta no encontrada' });
    }
    res.json({ actualizado: true });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

app.delete('/api/preguntas/:id', async (req, res) => {
  try {
    const [result] = await pool.query('DELETE FROM preguntas WHERE id = ?', [req.params.id]);
    if (result.affectedRows === 0) {
      return res.status(404).json({ mensaje: 'Pregunta no encontrada' });
    }
    res.json({ eliminado: true });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// ==========================================
// 5. APLICACIONES, CÓDIGO TEMPORAL E HISTORIAL
// ==========================================
app.post('/api/aplicaciones', async (req, res) => {
  const idEstudiante = req.body.idEstudiante || req.body.id_estudiante;
  const idInstrumento = req.body.idInstrumento || req.body.id_instrumento;
  const fechaInicio = req.body.fechaInicio || req.body.fecha_inicio || new Date().toISOString().slice(0, 16).replace('T', ' ');
  const codigoAcceso = (req.body.codigoAcceso || crypto.randomBytes(3).toString('hex')).toUpperCase();

  try {
    const [result] = await pool.query(
      `INSERT INTO aplicaciones (id_estudiante, id_instrumento, codigo_acceso, estado, fecha_inicio, usuario_profesional)
       VALUES (?, ?, ?, 'Pendiente', ?, 'Psicólogo PIE')`,
      [idEstudiante, idInstrumento, codigoAcceso, fechaInicio]
    );
    res.status(201).json({
      id: result.insertId,
      idEstudiante,
      idInstrumento,
      codigoAcceso,
      estado: 'Pendiente',
      fechaInicio,
      usuarioProfesional: 'Psicólogo PIE'
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Historial con filtro opcional: /api/aplicaciones?estado=Finalizada
app.get('/api/aplicaciones', async (req, res) => {
  const { estado } = req.query;
  const filtrar = estado && estado !== 'Todas';

  const sql = filtrar
    ? `SELECT id, id_estudiante AS idEstudiante, id_instrumento AS idInstrumento,
              codigo_acceso AS codigoAcceso, estado, fecha_inicio AS fechaInicio,
              fecha_fin AS fechaFin, puntaje_total AS puntajeTotal,
              observacion_profesional AS observacionProfesional,
              usuario_profesional AS usuarioProfesional, fecha_modificacion AS fechaModificacion
       FROM aplicaciones WHERE estado = ? ORDER BY id DESC`
    : `SELECT id, id_estudiante AS idEstudiante, id_instrumento AS idInstrumento,
              codigo_acceso AS codigoAcceso, estado, fecha_inicio AS fechaInicio,
              fecha_fin AS fechaFin, puntaje_total AS puntajeTotal,
              observacion_profesional AS observacionProfesional,
              usuario_profesional AS usuarioProfesional, fecha_modificacion AS fechaModificacion
       FROM aplicaciones ORDER BY id DESC`;

  try {
    const [rows] = filtrar ? await pool.query(sql, [estado]) : await pool.query(sql);
    res.json(rows);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Validación de código temporal del alumno (Pendiente -> En desarrollo)
app.get('/api/aplicaciones/codigo/:codigo', async (req, res) => {
  const codigo = req.params.codigo.trim().toUpperCase();

  try {
    const [rows] = await pool.query(
      `SELECT id, id_estudiante AS idEstudiante, id_instrumento AS idInstrumento,
              codigo_acceso AS codigoAcceso, estado, fecha_inicio AS fechaInicio
       FROM aplicaciones WHERE codigo_acceso = ? AND estado = 'Pendiente'`,
      [codigo]
    );

    if (rows.length === 0) {
      return res.status(404).json({ mensaje: 'Código no válido o ya utilizado' });
    }

    const aplicacion = rows[0];
    await pool.query("UPDATE aplicaciones SET estado = 'En desarrollo' WHERE id = ?", [aplicacion.id]);
    aplicacion.estado = 'En desarrollo';

    res.json(aplicacion);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// ==========================================
// 6. RESPUESTAS, CÁLCULO DINÁMICO Y REVISIÓN
// ==========================================
app.post('/api/respuestas', async (req, res) => {
  const { idAplicacion, fechaFin, respuestas } = req.body;
  if (!idAplicacion || !Array.isArray(respuestas) || respuestas.length === 0) {
    return res.status(400).json({ mensaje: 'Datos de respuestas incompletos' });
  }

  const conn = await pool.getConnection();
  try {
    await conn.beginTransaction();

    for (const item of respuestas) {
      await conn.query(
        'INSERT INTO respuestas (id_aplicacion, id_pregunta, valor) VALUES (?, ?, ?)',
        [idAplicacion, item.idPregunta, item.valor]
      );
    }

    const cierre = fechaFin || new Date().toISOString().slice(0, 16).replace('T', ' ');
    await conn.query(
      "UPDATE aplicaciones SET estado = 'Finalizada', fecha_fin = ? WHERE id = ?",
      [cierre, idAplicacion]
    );

    await conn.commit();
    res.status(201).json({ guardado: true, estado: 'Finalizada' });
  } catch (error) {
    await conn.rollback();
    res.status(500).json({ error: error.message });
  } finally {
    conn.release();
  }
});

// Obtiene respuestas de una entrega + puntaje calculado dinámicamente
app.get('/api/aplicaciones/:id/detalle', async (req, res) => {
  try {
    const [rows] = await pool.query(
      `SELECT r.id, r.id_aplicacion, r.id_pregunta, r.valor, p.opciones, p.valor_puntos
       FROM respuestas r
       INNER JOIN preguntas p ON r.id_pregunta = p.id
       WHERE r.id_aplicacion = ? ORDER BY r.id_pregunta ASC`,
      [req.params.id]
    );

    let puntajeCalculado = 0;
    const respuestas = rows.map(r => {
      const opciones = r.opciones.split(',').map(o => o.trim());
      const puntos = r.valor_puntos.split(',').map(p => parseInt(p.trim(), 10) || 0);
      const idx = opciones.findIndex(o => o.toLowerCase() === r.valor.trim().toLowerCase());
      if (idx !== -1 && idx < puntos.length) {
        puntajeCalculado += puntos[idx];
      }
      return {
        id: r.id,
        idAplicacion: r.id_aplicacion,
        idPregunta: r.id_pregunta,
        valor: r.valor
      };
    });

    res.json({ respuestas, puntajeCalculado });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Guarda observación profesional y puntaje final (Finalizada -> Revisada)
app.put('/api/aplicaciones/:id/revision', async (req, res) => {
  const { puntajeTotal, observacionProfesional, fechaModificacion } = req.body;
  const fechaMod = fechaModificacion || new Date().toISOString().slice(0, 16).replace('T', ' ');

  try {
    const [result] = await pool.query(
      `UPDATE aplicaciones
       SET puntaje_total = ?, observacion_profesional = ?, estado = 'Revisada', fecha_modificacion = ?
       WHERE id = ?`,
      [Number(puntajeTotal) || 0, observacionProfesional.trim(), fechaMod, req.params.id]
    );
    if (result.affectedRows === 0) {
      return res.status(404).json({ mensaje: 'Aplicación no encontrada' });
    }
    res.json({ revisada: true, estado: 'Revisada' });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

const PORT = process.env.PORT || 8080;
app.listen(PORT, '0.0.0.0', () => {
  console.log(`Servidor MPAZ PsicoEvalúa activo en http://localhost:${PORT}`);
});