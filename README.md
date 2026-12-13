# Cine Kinal — Sistema de Administración Cinematográfica

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-2C2255)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?logo=apachemaven&logoColor=white)
![Versión](https://img.shields.io/badge/versión-1.1.3-F49900)

Aplicación de escritorio desarrollada en **Java 21 + JavaFX 21** para la gestión integral de un cine: cartelera, venta de boletos con código QR, verificación de entradas, administración de películas y salas, control de empleados con jerarquías, reportes de ingresos y cortes de caja.

El proyecto incluye un **rediseño visual v1.1.3** con tema oscuro/claro, identidad navy/oro, login y registro oscuros con carrusel de pósters a todo el panel (con respaldo local si no hay cartelera vigente), dashboard con KPI cards y cartelera con pósters reales.

> Proyecto de portafolio. Desarrollado como proyecto bimestral (4.º bimestre) por **Gustavo Barillas — carné 2026256**.

---

## Vista previa

| Login | Registro |
|:---:|:---:|
| ![Login de Cine Kinal](docs/capturas/login.png) | ![Registro de Cine Kinal](docs/capturas/registro.png) |
| **Panel principal** | **Cartelera y compra** |
| ![Panel principal](docs/capturas/menu.png) | ![Cartelera con pósters reales](docs/capturas/cartelera.png) |
| **Solicitudes pendientes** | **Mis solicitudes** |
| ![Solicitudes pendientes con tema oscuro](docs/capturas/solicitudes.png) | ![Mis solicitudes con tema oscuro](docs/capturas/mis-solicitudes.png) |
| **Tema claro** | |
| ![Panel principal en tema claro](docs/capturas/menu-claro.png) | |

*Capturas de la interfaz v1.1.3 con datos reales. El smoke test del `.exe` empaquetado se documenta en `docs/EMPAQUETADO.md`.*

---

## Diseño

Rediseño **v1.1.3** con la identidad visual de Cine Kinal:

- **Login y registro oscuros a pantalla completa** con carrusel automático de pósters de la cartelera que llena el panel visual de extremo a extremo (fade in/out cada 5 s), panel navy de formulario y foco dorado en los campos. El carrusel se reconstruye al iniciar sesión, por lo que refleja las películas vigentes.
- **Respaldo del carrusel:** si no hay funciones vigentes o falla la consulta de cartelera, se muestran los pósters locales de Spider-Verse, Interstellar y Evangelion; el panel visual nunca queda vacío.
- **Panel principal** con sidebar de 260 px, banner de sala, 4 KPI cards, cartelera destacada, accesos rápidos y botón flotante ⚙ para preferencias.
- **Cartelera** con tarjetas de póster real, título/género/duración sobre un degradado, filtros HOY/MAÑANA/TODAS, selector de fecha, mapa de asientos y panel lateral de detalle.
- **Registro** con la misma estética split-screen y el mismo carrusel, formulario oscuro a pantalla completa (sin tarjeta), validación visual y créditos de autoría en el footer. El logo de Cine Kinal usa el PNG oficial sobre un chip navy con borde dorado.
- **Créditos de autoría** en el login y el registro: `© 2026 — Gustavo Barillas` y `Cine Kinal — Todos los derechos reservados`.
- **Acceso al portafolio:** el nombre del usuario en el sidebar y el chip `CV` abren el currículum en PDF desde `PORTAFOLIOS`; si el archivo no existe, se usan los fallbacks documentados en `MainMenuController`.
- **Tablas al ancho completo:** las 18 `TableView` usan `CONSTRAINED_RESIZE_POLICY`; el contenido de las celdas está centrado y cada columna tiene un separador vertical. Las tablas de Solicitudes pendientes, Mis solicitudes y Corte de caja usan la clase oscura `tabla-generica`, sin fondo blanco ni hueco derecho.
- **Tema oscuro por defecto** y **tema claro** completo, conmutables desde el engranaje del panel principal. El tema claro se implementa como overrides `.root.light-theme` dentro de `cine-kinal-theme.css`; no hay un `dark-theme.css` separado.
- **Sidebar sin emojis pictóricos:** las secciones usan solo texto para mantener la legibilidad y evitar dependencias de fuentes; los chips KPI conservan sus letras P/F/B/Q.
- Las demás pantallas heredan la hoja maestra `cine-kinal-theme.css` y los componentes compartidos.

| Token | Valor | Uso |
|---|---|---|
| Navy profundo | `#070B1F` | Fondos principales, sidebar y cabeceras |
| Navy superficie | `#0E1430` | Tarjetas y paneles |
| Oro Kinal | `#F49900` | Acento principal, botones y bordes activos |
| Oro suave | `#B8A839` | Acento secundario y textos sobre oscuro |
| Éxito | `#15803D` | Asientos libres y estados correctos |
| Peligro | `#B91C1C` | Asientos ocupados y errores |
| Advertencia | `#B45309` | Alertas y pendientes |
| Fondo claro | `#F0F2F5` | Área de contenido en tema claro |

La tipografía es **Segoe UI**. Los íconos KPI usan chips sólidos con letras (P, F, B, Q) y el engranaje de preferencias se mantiene como botón flotante.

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
| Empaquetado | `jpackage` (app-image y MSI) |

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

Después del esquema, carga funciones de demostración para **hoy y mañana** (el script es idempotente y usa `CURDATE()`):

```powershell
mysql -h 127.0.0.1 -P 3306 -u IN4AV -p < database/08_datos_demo_cartelera.sql
```

Esto permite ver la cartelera con los tres pósters desde el primer arranque.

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

Inicia sesión con el usuario de prueba `duenio` / `admin123`, o crea una cuenta de cliente desde **Regístrate aquí**.

### 4. Pruebas

```powershell
mvn -B clean package
```

Resultado esperado: **73 pruebas, 0 fallos** (servicios, modelos y utilidades) y `BUILD SUCCESS`.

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

# App-image (.exe) + instalador MSI v1.1.3
powershell -ExecutionPolicy Bypass -File scripts/package-windows.ps1
```

Artefactos generados:

| Artefacto | Ruta |
|---|---|
| Fat JAR | `target/aplicacion-cine-solitario-gb2026256-1.1.3.jar` |
| App-image `.exe` | `target/dist/app-image/CineKinal/CineKinal.exe` |
| Instalador MSI | `target/dist-msi/CineKinal-1.1.3.msi` |

El script usa `jpackage` y requiere **WiX Toolset 3.x** para el MSI. El smoke test verificado incluye el arranque del `.exe` con ventana principal; la verificación funcional de v1.1.3 cubre login y registro oscuros con carrusel a todo el panel (incluido el respaldo local sin cartelera), logo corregido, panel con acceso al CV, cartelera y tablas de solicitudes centradas con separadores verticales.

> **Nota de empaquetado:** en esta máquina el pipeline gráfico por hardware de la app-image dejaba la escena inicial sin pintar. El script aplica `-Dprism.order=sw` a la app-image y al MSI para forzar renderizado software estable, y limpia los artefactos de solo lectura (`target/dist`, `target/dist-msi`) antes de recompilar.

Ver `docs/EMPAQUETADO.md` para el detalle del proceso.

---

## Estructura del proyecto

```
Aplicacion-Cine-Kinal-GusBari2026256/
├── database/                  # DDL, datos, procedimientos, regresión y demo de cartelera
├── docs/                      # Documentación técnica y capturas de producción
│   └── capturas/              # Login, registro, panel, cartelera, solicitudes y tema claro
├── scripts/                   # Empaquetado Windows (.exe + MSI)
├── src/
│   ├── main/
│   │   ├── java/org/cinekinal/system/
│   │   │   ├── ClasePrincipal.java      # Punto de entrada JavaFX
│   │   │   ├── Launcher.java            # Entrada del fat JAR / jpackage
│   │   │   ├── config/                  # AppConfig + ConexionDB
│   │   │   ├── controller/              # 17 controladores FXML
│   │   │   ├── model/                   # 16 entidades y enums
│   │   │   ├── repository/              # 11 repositorios JDBC
│   │   │   ├── service/                 # 6 servicios de negocio
│   │   │   └── utils/                   # Sesión, escenas, tema, pósters, QR y validaciones
│   │   └── resources/org/cinekinal/system/
│   │       ├── view/                    # 17 vistas FXML
│   │       ├── styles/                  # 5 hojas de estilo CSS
│   │       └── resources/imagenes/      # Logo, banners y pósters reales
│   └── test/java/org/cinekinal/system/  # 10 clases de prueba (73 tests)
├── pom.xml
└── README.md
```

---

## Documentación

| Documento | Contenido |
|---|---|
| [`docs/ESTADO_ACTUAL_PARA_IA.md`](docs/ESTADO_ACTUAL_PARA_IA.md) | Estado del proyecto, rediseño, funcionalidades, pendientes y resultados de pruebas |
| [`docs/ARQUITECTURA.md`](docs/ARQUITECTURA.md) | Capas, patrones, flujos de autenticación y compra |
| [`docs/ESQUEMA_BD.md`](docs/ESQUEMA_BD.md) | Tablas, relaciones y procedimientos almacenados |
| [`docs/EMPAQUETADO.md`](docs/EMPAQUETADO.md) | Generación de `.exe` y MSI con `jpackage` |

---

## Créditos de imágenes

Los pósters y fotogramas de **Spider-Man: Across the Spider-Verse**, **Interstellar** y **Evangelion: 3.0+1.0 Thrice Upon a Time** se utilizan únicamente con fines académicos y de demostración en este proyecto de portafolio. Los derechos pertenecen a sus respectivos titulares.

---

## Licencia

Proyecto académico y de portafolio. Uso libre con atribución.
