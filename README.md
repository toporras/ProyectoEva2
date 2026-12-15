CREATE DATABASE IF NOT EXISTS mpaz_psicoevalua CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mpaz_psicoevalua;

CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario VARCHAR(50) UNIQUE NOT NULL,
    clave VARCHAR(100) NOT NULL,
    nombre_profesional VARCHAR(100) NOT NULL
);

CREATE TABLE estudiantes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre_ficticio VARCHAR(100) NOT NULL,
    curso VARCHAR(50) NOT NULL
);

CREATE TABLE instrumentos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    descripcion TEXT NOT NULL,
    rango_edad VARCHAR(50) NOT NULL,
    tiempo_estimado INT NOT NULL,
    estado_instrumento VARCHAR(50) NOT NULL
);

CREATE TABLE preguntas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_instrumento INT NOT NULL,
    texto_pregunta TEXT NOT NULL,
    opciones TEXT NOT NULL,
    valor_puntos VARCHAR(100) NOT NULL,
    FOREIGN KEY (id_instrumento) REFERENCES instrumentos(id) ON DELETE CASCADE
);

CREATE TABLE aplicaciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_estudiante INT NOT NULL,
    id_instrumento INT NOT NULL,
    codigo_acceso VARCHAR(10) UNIQUE NOT NULL,
    estado VARCHAR(30) NOT NULL,
    fecha_inicio VARCHAR(30) NOT NULL,
    fecha_fin VARCHAR(30) NULL,
    puntaje_total INT NULL,
    observacion_profesional TEXT NULL,
    usuario_profesional VARCHAR(100) NOT NULL,
    fecha_modificacion VARCHAR(30) NULL,
    FOREIGN KEY (id_estudiante) REFERENCES estudiantes(id),
    FOREIGN KEY (id_instrumento) REFERENCES instrumentos(id)
);

CREATE TABLE respuestas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_aplicacion INT NOT NULL,
    id_pregunta INT NOT NULL,
    valor VARCHAR(150) NOT NULL,
    FOREIGN KEY (id_aplicacion) REFERENCES aplicaciones(id) ON DELETE CASCADE,
    FOREIGN KEY (id_pregunta) REFERENCES preguntas(id)
);

-- Datos semilla iniciales
INSERT INTO usuarios (usuario, clave, nombre_profesional) VALUES ('admin', '1234', 'Psicólogo PIE');
INSERT INTO estudiantes (nombre_ficticio, curso) VALUES ('Estudiante Ficticio A', '5° Básico'), ('Estudiante Ficticio B', '6° Básico');
INSERT INTO instrumentos (titulo, descripcion, rango_edad, tiempo_estimado, estado_instrumento)
VALUES ('Cuestionario de Adaptación Escolar (Simulado)', 'Evaluación psicoeducativa no diagnóstica.', '10-12 años', 15, 'Disponible');
INSERT INTO preguntas (id_instrumento, texto_pregunta, opciones, valor_puntos)
VALUES (1, '¿Cómo te sientes al trabajar en equipo durante las clases?', 'Muy cómodo,Cómodo,A veces incómodo,Incómodo', '3,2,1,0');
