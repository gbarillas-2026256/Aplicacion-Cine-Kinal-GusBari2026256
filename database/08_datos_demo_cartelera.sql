-- ============================================================
-- Datos de demostración para la cartelera de Cine Kinal
-- Crea funciones para HOY y MAÑANA de las tres películas del
-- catálogo, usando la primera sala disponible.
--
-- Es idempotente: no duplica una función si ya existe una con la
-- misma película, fecha y hora.
--
-- Uso:
--   mysql -u IN4AV -p cine_db_gb2026256_in4av < 08_datos_demo_cartelera.sql
-- ============================================================

USE cine_db_gb2026256_in4av;

SET @sala = (SELECT id_sala FROM salas ORDER BY nombre_sala LIMIT 1);

SET @spiderverse = (SELECT id_pelicula FROM peliculas
                    WHERE titulo LIKE 'Spider-Man:%' LIMIT 1);
SET @interstellar = (SELECT id_pelicula FROM peliculas
                     WHERE titulo = 'Interstellar' LIMIT 1);
SET @evangelion = (SELECT id_pelicula FROM peliculas
                   WHERE titulo LIKE 'Evangelion:%' LIMIT 1);

-- HOY
INSERT INTO funciones (id_funcion, id_pelicula, id_sala, fecha, hora, precio_base)
SELECT UUID(), @spiderverse, @sala, CURDATE(), '14:30:00', 45.00
WHERE NOT EXISTS (
    SELECT 1 FROM funciones
    WHERE fecha = CURDATE() AND id_pelicula = @spiderverse AND hora = '14:30:00'
);

INSERT INTO funciones (id_funcion, id_pelicula, id_sala, fecha, hora, precio_base)
SELECT UUID(), @interstellar, @sala, CURDATE(), '17:00:00', 45.00
WHERE NOT EXISTS (
    SELECT 1 FROM funciones
    WHERE fecha = CURDATE() AND id_pelicula = @interstellar AND hora = '17:00:00'
);

INSERT INTO funciones (id_funcion, id_pelicula, id_sala, fecha, hora, precio_base)
SELECT UUID(), @evangelion, @sala, CURDATE(), '19:30:00', 45.00
WHERE NOT EXISTS (
    SELECT 1 FROM funciones
    WHERE fecha = CURDATE() AND id_pelicula = @evangelion AND hora = '19:30:00'
);

-- MAÑANA
INSERT INTO funciones (id_funcion, id_pelicula, id_sala, fecha, hora, precio_base)
SELECT UUID(), @spiderverse, @sala, CURDATE() + INTERVAL 1 DAY, '14:30:00', 45.00
WHERE NOT EXISTS (
    SELECT 1 FROM funciones
    WHERE fecha = CURDATE() + INTERVAL 1 DAY
      AND id_pelicula = @spiderverse AND hora = '14:30:00'
);

INSERT INTO funciones (id_funcion, id_pelicula, id_sala, fecha, hora, precio_base)
SELECT UUID(), @interstellar, @sala, CURDATE() + INTERVAL 1 DAY, '17:00:00', 45.00
WHERE NOT EXISTS (
    SELECT 1 FROM funciones
    WHERE fecha = CURDATE() + INTERVAL 1 DAY
      AND id_pelicula = @interstellar AND hora = '17:00:00'
);

INSERT INTO funciones (id_funcion, id_pelicula, id_sala, fecha, hora, precio_base)
SELECT UUID(), @evangelion, @sala, CURDATE() + INTERVAL 1 DAY, '19:30:00', 45.00
WHERE NOT EXISTS (
    SELECT 1 FROM funciones
    WHERE fecha = CURDATE() + INTERVAL 1 DAY
      AND id_pelicula = @evangelion AND hora = '19:30:00'
);

SELECT f.fecha, f.hora, p.titulo, s.nombre_sala, f.precio_base
FROM funciones f
INNER JOIN peliculas p ON p.id_pelicula = f.id_pelicula
INNER JOIN salas s ON s.id_sala = f.id_sala
WHERE f.fecha >= CURDATE()
ORDER BY f.fecha, f.hora;
