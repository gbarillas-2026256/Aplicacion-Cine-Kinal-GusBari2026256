# Esquema de base de datos — Cine Kinal

**Motor:** MySQL 8.0+ (compatible con MySQL 8.4)  
**Base de datos:** `cine_db_gb2026256_in4av`  
**Usuario de la app:** `IN4AV` (creado por `database/01_tablas.sql`)

---

## 1. Scripts de base de datos

| Archivo | Propósito |
|---|---|
| `database/01_tablas.sql` | Crea la base de datos, el usuario, las 12 tablas, llaves e índices |
| `database/02_datos_iniciales.sql` | Catálogo fijo: puestos, usuario Dueño, sala IMAX, películas y funciones de ejemplo |
| `database/03_procedimientos_empleados.sql` | Procedimientos de empleados, solicitudes y reportes |
| `database/04_procedimientos_clientes.sql` | Procedimientos de clientes (registro, login, VIP) |
| `database/05_procedimientos_peliculas_salas.sql` | Procedimientos de películas, salas y asientos |
| `database/06_procedimientos_funciones_boletos.sql` | Procedimientos de cartelera, compra y consulta de boletos |
| `database/07_procedimientos_reportes.sql` | Procedimientos de reportes y cortes de caja |
| `database/cine_db_completo.sql` | Todos los scripts anteriores consolidados (instalación en un solo paso) |
| `database/regresion_cine.sql` | 14 verificaciones de integridad; falla con exit code ≠ 0 si algo está mal |

### Instalación rápida

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p < database/cine_db_completo.sql
```

### Regresión de integridad

```powershell
mysql -h 127.0.0.1 -P 3306 -u IN4AV -p < database/regresion_cine.sql
```

---

## 2. Tablas

### 2.1 `Puestos`
Catálogo de roles con jerarquía numérica (menor número = más privilegios).

| Columna | Tipo | Notas |
|---|---|---|
| `id_puesto` | INT AUTO_INCREMENT | PK |
| `nombre_puesto` | VARCHAR(40) | Dueño, Gerente, Encargado, Empleado |
| `nivel_jerarquico` | INT | 1 = Dueño … 4 = Empleado |

### 2.2 `Empleados`
Personal del cine con credenciales de acceso.

| Columna | Tipo | Notas |
|---|---|---|
| `id_empleado` | VARCHAR(36) | PK (UUID) |
| `nombres`, `apellidos` | VARCHAR(60) | |
| `correo` | VARCHAR(80) | UNIQUE (`uq_empleados_correo`) |
| `usuario` | VARCHAR(30) | UNIQUE (`uq_empleados_usuario`) |
| `password` | VARCHAR(60) | |
| `id_puesto` | INT | FK → `Puestos` |
| `activo` | BOOLEAN | Baja lógica |
| `motivo_baja` | VARCHAR(255) | |

### 2.3 `Solicitudes`
Flujo de aprobación para acciones sensibles.

| Columna | Tipo | Notas |
|---|---|---|
| `id_solicitud` | VARCHAR(36) | PK |
| `id_solicitante` | VARCHAR(36) | FK → `Empleados` |
| `id_aprobador` | VARCHAR(36) | FK → `Empleados` (NULL si pendiente) |
| `accion` | VARCHAR(120) | Descripción de la acción |
| `motivo` | VARCHAR(255) | |
| `estado` | VARCHAR(15) | PENDIENTE / APROBADA / RECHAZADA |
| `fecha_solicitud` | DATETIME | |
| `fecha_respuesta` | DATETIME | |
| `motivo_respuesta` | VARCHAR(255) | |

### 2.4 `ReportesEmpleados`
Reportes internos sobre empleados.

| Columna | Tipo | Notas |
|---|---|---|
| `id_reporte` | VARCHAR(36) | PK |
| `id_empleado` | VARCHAR(36) | FK → `Empleados` |
| `id_reportador` | VARCHAR(36) | FK → `Empleados` |
| `tipo_reporte` | VARCHAR(60) | |
| `descripcion` | VARCHAR(500) | |
| `fecha_reporte` | DATETIME | |

### 2.5 `Clientes`
Clientes registrados del cine.

| Columna | Tipo | Notas |
|---|---|---|
| `id_cliente` | VARCHAR(36) | PK |
| `nombres`, `apellidos` | VARCHAR(60) | |
| `correo` | VARCHAR(80) | UNIQUE (`uq_clientes_correo`) |
| `usuario` | VARCHAR(30) | UNIQUE (`uq_clientes_usuario`) |
| `password` | VARCHAR(60) | |
| `es_vip` | BOOLEAN | |
| `fecha_registro` | DATETIME | |

### 2.6 `Peliculas`
Catálogo de películas.

| Columna | Tipo | Notas |
|---|---|---|
| `id_pelicula` | VARCHAR(36) | PK |
| `titulo` | VARCHAR(120) | |
| `genero` | VARCHAR(60) | |
| `clasificacion` | VARCHAR(10) | |
| `duracion_min` | INT | |
| `sinopsis` | VARCHAR(500) | |
| `poster_url` | VARCHAR(300) | |
| `trailer_url` | VARCHAR(300) | |
| `activa` | BOOLEAN | Baja lógica |

### 2.7 `Salas`
Salas del cine.

| Columna | Tipo | Notas |
|---|---|---|
| `id_sala` | VARCHAR(36) | PK |
| `nombre_sala` | VARCHAR(40) | |
| `tipo_sala` | VARCHAR(20) | Normal / IMAX / 3D / VIP |
| `filas` | INT | |
| `columnas` | INT | |

### 2.8 `Asientos`
Butacas por sala (pertenecen a la sala, no a la función).

| Columna | Tipo | Notas |
|---|---|---|
| `id_asiento` | VARCHAR(36) | PK |
| `id_sala` | VARCHAR(36) | FK → `Salas` |
| `fila` | VARCHAR(2) | A, B, C… |
| `numero` | INT | 1..N |

Restricción `uq_asientos_posicion (id_sala, fila, numero)` evita butacas duplicadas.

### 2.9 `Funciones`
Programación de películas en salas y horarios.

| Columna | Tipo | Notas |
|---|---|---|
| `id_funcion` | VARCHAR(36) | PK |
| `id_pelicula` | VARCHAR(36) | FK → `Peliculas` |
| `id_sala` | VARCHAR(36) | FK → `Salas` |
| `fecha` | DATE | |
| `hora` | TIME | |
| `precio_base` | DECIMAL(6,2) | |

Índice `idx_funciones_fecha` para consultas de cartelera por fecha.

### 2.10 `Boletos`
Entradas vendidas (cliente + función + asiento).

| Columna | Tipo | Notas |
|---|---|---|
| `id_boleto` | VARCHAR(36) | PK (UUID usado en el QR) |
| `id_funcion` | VARCHAR(36) | FK → `Funciones` |
| `id_cliente` | VARCHAR(36) | FK → `Clientes` |
| `id_asiento` | VARCHAR(36) | FK → `Asientos` |
| `precio_final` | DECIMAL(6,2) | |
| `fecha_compra` | DATETIME | |

**Restricción clave:** `uq_boletos_asiento_funcion (id_funcion, id_asiento)` impide vender el mismo asiento dos veces para la misma función.

### 2.11 `CortesCaja`
Cierre de caja diario por empleado.

| Columna | Tipo | Notas |
|---|---|---|
| `id_corte` | VARCHAR(36) | PK |
| `id_empleado` | VARCHAR(36) | FK → `Empleados` |
| `fecha_corte` | DATE | UNIQUE junto a empleado (`uq_corte_empleado_fecha`) |
| `total_entradas` | DECIMAL(10,2) | |
| `boletos_vendidos` | INT | |
| `total_dulceria` | DECIMAL(10,2) | |
| `total_general` | DECIMAL(10,2) | = entradas + dulcería |
| `observaciones` | VARCHAR(300) | |
| `fecha_registro` | DATETIME | |

### 2.12 `CorteDetalles`
Detalle de productos de dulcería por corte.

| Columna | Tipo | Notas |
|---|---|---|
| `id_detalle` | VARCHAR(36) | PK |
| `id_corte` | VARCHAR(36) | FK → `CortesCaja` (ON DELETE CASCADE) |
| `categoria` | VARCHAR(30) | |
| `descripcion` | VARCHAR(120) | |
| `cantidad` | INT | |
| `precio_unitario` | DECIMAL(8,2) | |
| `subtotal` | DECIMAL(10,2) | = cantidad × precio_unitario |

---

## 3. Procedimientos almacenados (31)

### Empleados y solicitudes (10)
`sp_crear_empleado`, `sp_login_empleado`, `sp_obtener_empleados`, `sp_desactivar_empleado`,
`sp_editar_empleado`, `sp_reportar_empleado`, `sp_crear_solicitud`, `sp_responder_solicitud`,
`sp_obtener_solicitudes_pendientes`, `sp_obtener_solicitudes_por_empleado`.

### Clientes (3)
`sp_crear_cliente`, `sp_login_cliente`, `sp_actualizar_vip`.

### Películas y salas (6)
`sp_crear_pelicula`, `sp_obtener_peliculas`, `sp_desactivar_pelicula`, `sp_editar_pelicula`,
`sp_crear_sala`, `sp_obtener_salas`, `sp_obtener_asientos_por_sala`.

### Funciones y boletos (6)
`sp_crear_funcion`, `sp_obtener_cartelera`, `sp_obtener_cartelera_por_fecha`,
`sp_obtener_asientos_ocupados`, `sp_comprar_boleto`, `sp_obtener_boletos_por_cliente`.

### Reportes y cortes de caja (12)
`sp_reporte_ingresos_por_dia`, `sp_reporte_ingresos_por_pelicula`, `sp_reporte_resumen_hoy`,
`sp_reporte_top_peliculas`, `sp_reporte_ocupacion_funcion`, `sp_reporte_ocupacion_cartelera`,
`sp_corte_entradas_del_dia`, `sp_corte_entradas_por_pelicula`, `sp_corte_crear`,
`sp_corte_agregar_detalle`, `sp_corte_obtener_por_fecha`, `sp_corte_obtener_detalles`,
`sp_corte_existe`.

---

## 4. Diagrama de relaciones (simplificado)

```
Puestos 1 ─── N Empleados
Empleados 1 ─── N Solicitudes (solicitante / aprobador)
Empleados 1 ─── N ReportesEmpleados
Empleados 1 ─── N CortesCaja
CortesCaja 1 ─── N CorteDetalles

Salas 1 ─── N Asientos
Salas 1 ─── N Funciones
Peliculas 1 ─── N Funciones
Funciones 1 ─── N Boletos
Asientos 1 ─── N Boletos
Clientes 1 ─── N Boletos
```

---

## 5. Verificación de integridad

`database/regresion_cine.sql` valida 14 reglas, entre ellas:

1. Boletos sin función, asiento o cliente válido.
2. Asientos duplicados por función.
3. Asientos por sala iguales a `filas × columnas`.
4. Funciones con película o sala inexistente.
5. Precios base y finales positivos.
6. Totales de cortes de caja consistentes.
7. Subtotales de detalles de corte consistentes.
8. Detalles de corte huérfanos.
9. Empleados sin puesto válido.
10. Estados de solicitud válidos.
11. Películas activas con duración válida.
12. Niveles jerárquicos entre 1 y 4.

Si alguna regla falla, el procedimiento lanza `SQLSTATE 45000` y el cliente MySQL retorna código de salida distinto de cero.
