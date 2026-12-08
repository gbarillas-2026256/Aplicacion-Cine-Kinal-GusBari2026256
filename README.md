# Cine Kinal — Sistema de Administración Cinematográfica

Aplicación de escritorio desarrollada en **Java 21 + JavaFX** para la gestión integral de un cine: cartelera, venta de boletos con código QR, verificación de entradas, administración de películas y salas, control de empleados con jerarquías, reportes de ingresos y cortes de caja.

> Proyecto de portafolio. Desarrollado como proyecto bimestral (4.º bimestre) por Gustavo Barillas — carné 2026256.

---

## Características principales

### Para clientes
- Registro e inicio de sesión como cliente.
- Cartelera con póster, sinopsis, clasificación y tráiler oficial.
- Compra de boletos con selección visual de asiento.
- Pago simulado con tarjeta (validación de número, vencimiento y CVV).
- Boleto con **código QR** único para el ingreso.
- Historial de boletos comprados.

### Para empleados y administración
- Login diferenciado por rol (Dueño, Gerente, Encargado, Empleado).
- **Venta en taquilla** para público general.
- **Verificación de entradas** escaneando/consultando el código QR.
- Administración de películas (alta, edición, baja lógica, póster y tráiler).
- Administración de salas y funciones.
- Cambio de precio de boletos.
- Gestión de empleados y bajas.
- Flujo de **solicitudes y aprobaciones** para acciones sensibles según jerarquía.
- Reportes de ingresos por día, película y ocupación.
- **Corte de caja** diario con detalle de dulcería.
- Mensajería interna entre empleados.

---

## Tecnologías

| Componente | Versión |
|---|---|
| Java | 21 (LTS) |
| JavaFX | 21 |
| MySQL | 8.0+ (compatible con 8.4) |
| MySQL Connector/J | 9.6.0 |
| ZXing (QR) | 3.5.3 |
| JUnit 5 | 5.11.0 |
| Mockito | 5.14.2 |
| Maven | 3.9+ |

---

## Requisitos

- **JDK 21** (`java -version` debe mostrar 21).
- **Maven 3.9+** (`mvn -v`).
- **MySQL 8.0 o superior** corriendo en `localhost:3306`.
- Windows 10/11 (el empaquetado con `jpackage` está orientado a Windows).

---

## Instalación

### 1. Crear la base de datos

Ejecuta el script consolidado como usuario con privilegios (por ejemplo `root`):

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p < database/cine_db_completo.sql
```

El script crea:
- La base de datos `cine_db_gb2026256_in4av`.
- El usuario `IN4AV` con permisos sobre esa base.
- Las 12 tablas, índices y 31 procedimientos almacenados.
- Datos iniciales: puestos, usuario Dueño, sala IMAX, 3 películas y funciones de ejemplo.

### 2. Configurar la conexión (opcional)

Los valores por defecto están en `src/main/resources/application.properties` y funcionan con la instalación local estándar. Para usar otra configuración, define variables de entorno (tienen prioridad sobre el archivo):

| Variable | Default |
|---|---|
| `DB_HOST` | `localhost` |
| `DB_PORT` | `3306` |
| `DB_NAME` | `cine_db_gb2026256_in4av` |
| `DB_USER` | `IN4AV` |
| `DB_PASSWORD` | `&mnid4AV` |

### 3. Compilar y ejecutar

```powershell
# Compilar
mvn clean compile

# Ejecutar la aplicación
mvn javafx:run
```

### 4. Pruebas

```powershell
mvn -B test
```

Resultado esperado: **73 pruebas, 0 fallos** (servicios, modelos y utilidades).

### 5. Regresión de base de datos

```powershell
mysql -h 127.0.0.1 -P 3306 -u IN4AV -p < database/regresion_cine.sql
```

Resultado esperado: `REGRESION OK: 14 verificaciones de integridad pasaron` y código de salida 0.

---

## Usuarios de prueba

| Rol | Usuario | Contraseña | Origen |
|---|---|---|---|
| Dueño | `duenio` | `admin123` | `database/02_datos_iniciales.sql` |
| Cliente | — | — | Registrarse desde la pantalla de login |

---

## Empaquetado

```powershell
# JAR ejecutable con dependencias (fat JAR)
mvn clean package

# Ejecutar el JAR
java -jar target/aplicacion-cine-solitario-gb2026256-1.0.1.jar
```

El instalador `.exe` / MSI se genera con `jpackage` (ver `docs/EMPAQUETADO.md`).

---

## Estructura del proyecto

```
Aplicacion-Cine-Kinal-GusBari2026256/
├── database/                  # Scripts SQL (DDL, datos, procedimientos, regresión)
├── docs/                      # Documentación técnica
├── src/
│   ├── main/
│   │   ├── java/org/cinekinal/system/
│   │   │   ├── ClasePrincipal.java      # Punto de entrada JavaFX
│   │   │   ├── config/                  # AppConfig + ConexionDB
│   │   │   ├── controller/              # 17 controladores FXML
│   │   │   ├── model/                   # 16 entidades y enums
│   │   │   ├── repository/              # 11 repositorios JDBC
│   │   │   ├── service/                 # 6 servicios de negocio
│   │   │   └── utils/                   # Sesión, validaciones, QR, escenas
│   │   └── resources/org/cinekinal/system/
│   │       ├── view/                    # 17 vistas FXML
│   │       ├── styles/                  # 5 hojas de estilo CSS
│   │       └── resources/imagenes/      # Logos e imágenes
│   └── test/java/org/cinekinal/system/  # 10 clases de prueba (73 tests)
├── pom.xml
└── README.md
```

---

## Documentación

| Documento | Contenido |
|---|---|
| [`docs/ESTADO_ACTUAL_PARA_IA.md`](docs/ESTADO_ACTUAL_PARA_IA.md) | Estado del proyecto, funcionalidades, pendientes y resultados de pruebas |
| [`docs/ARQUITECTURA.md`](docs/ARQUITECTURA.md) | Capas, patrones, flujos de autenticación y compra |
| [`docs/ESQUEMA_BD.md`](docs/ESQUEMA_BD.md) | Tablas, relaciones y procedimientos almacenados |
| [`docs/EMPAQUETADO.md`](docs/EMPAQUETADO.md) | Generación de `.exe` y MSI con `jpackage` |

---

## Licencia

Proyecto académico y de portafolio. Uso libre con atribución.
