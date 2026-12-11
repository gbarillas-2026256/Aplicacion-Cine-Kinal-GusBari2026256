# Estado actual del proyecto — Cine Kinal

**Fecha:** 2026-12-11  
**Versión:** 1.1.0 (rediseño final)  
**Repositorio:** `https://github.com/gbarillas-2026256/Aplicacion-Cine-Kinal-GusBari2026256`  
**Rama:** `main` (rediseño integrado desde `feature/diseno-final`)

---

## 1. Alcance

Sistema de escritorio de administración cinematográfica con dos experiencias:

1. **Cliente:** registro, login, cartelera, compra de boletos con selección de asiento, pago simulado con tarjeta, boleto con QR e historial.
2. **Empleado/Administración:** venta en taquilla, verificación de entradas por QR, administración de películas, salas y funciones, cambio de precios, gestión de empleados, solicitudes con aprobación por jerarquía, reportes, mensajería interna y corte de caja.

---

## 2. Estado de funcionalidades

| Funcionalidad | Estado | Evidencia |
|---|---|---|
| Login de empleados y clientes | ✅ Completo | `LoginController`, `sp_login_empleado`, `sp_login_cliente` |
| Registro de clientes | ✅ Completo | `RegisterController`, `sp_crear_cliente` |
| Cartelera con filtros por fecha | ✅ Completo | `BuyTicketController`, `sp_obtener_cartelera*` |
| Compra de boletos con QR | ✅ Completo | `TicketService`, `QRCodeGenerator`, `sp_comprar_boleto` |
| Selección visual de asientos | ✅ Completo | `BuyTicketController`, `sp_obtener_asientos_ocupados` |
| Pago simulado con tarjeta | ✅ Completo | `BuyTicketController` (validación de 16 dígitos, MM/AA, CVV) |
| Historial de boletos del cliente | ✅ Completo | `MyTicketsController`, `sp_obtener_boletos_por_cliente` |
| Venta en taquilla | ✅ Completo | `BoxOfficeSaleController` |
| Verificación de entradas por QR | ✅ Completo | `VerifyEntryController` |
| Administración de películas | ✅ Completo | `ManageMoviesController`, `sp_crear_pelicula`, `sp_editar_pelicula`, `sp_desactivar_pelicula` |
| Administración de salas y funciones | ✅ Completo | `ManageShowtimesTheatersController`, `sp_crear_sala`, `sp_crear_funcion` |
| Cambio de precio | ✅ Completo | `ChangePriceController` |
| Gestión de empleados y bajas | ✅ Completo | `ManageUsersController`, `sp_crear_empleado`, `sp_desactivar_empleado` |
| Solicitudes y aprobaciones por jerarquía | ✅ Completo | `RequestsController`, `RequestService`, `PermissionService`, `sp_crear_solicitud`, `sp_responder_solicitud` |
| Mensajería interna | ✅ Completo | `MessagesController` |
| Reportes de ingresos y ocupación | ✅ Completo | `ReportsController`, `sp_reporte_*` |
| Corte de caja con detalle de dulcería | ✅ Completo | `CashClosingController`, `sp_corte_*` |
| Configuración externalizada | ✅ Completo | `AppConfig`, `application.properties`, variables de entorno |
| Rediseño visual v1.1.0 (Login, Principal, Cartelera, Registro) | ✅ Completo | `LoginView`, `MainMenuView`, `BuyTicketView`, `RegisterView`, `MovieCard` |
| Tema oscuro por defecto + tema claro | ✅ Completo | `ThemeManager`, `cine-kinal-theme.css`, engranaje ⚙ del panel |
| Pósters e imágenes reales | ✅ Completo | `PosterLoader`, `resources/imagenes/posters/`, banners |
| Datos demo de cartelera | ✅ Completo | `database/08_datos_demo_cartelera.sql` |
| Capturas de producción | ✅ Completo | `docs/capturas/` (login, registro, menú, cartelera, tema claro) |
| Empaquetado JAR + `.exe` + MSI | ✅ Completo | `scripts/package-windows.ps1`, `docs/EMPAQUETADO.md` |

---

## 3. Arquitectura

```
ClasePrincipal (JavaFX Application)
        │
        ▼
ViewFactory ──► FXML (view/*.fxml) ──► Controller (controller/*.java)
                                            │
                                            ▼
                                       Service (service/*.java)
                                            │
                                            ▼
                                    Repository (repository/*.java)
                                            │
                                            ▼
                                  ConexionDB / Db ──► MySQL (procedimientos)
```

- **Sin dependencias de frameworks** (no Spring, no Hibernate): JDBC directo con procedimientos almacenados.
- **Singleton** para `ConexionDB`, `SceneManager` y `AppConfig`.
- **Inyección por constructor** en los servicios para permitir pruebas con Mockito.
- **Patrón repositorio** para aislar SQL del negocio.
- **Capa de presentación compartida:** `ViewFactory` carga FXML y aplica la hoja maestra; `SceneManager` centraliza navegación y maximizado; `ThemeManager` alterna oscuro/claro; `PosterLoader` resuelve pósters con fallback.
- **Recursos UTF-8 sin BOM:** todos los `.fxml` y `.css` se guardan sin BOM; el BOM rompía el parseo en runtime.
- **MovieCard con `<fx:root>`:** el loader debe usar `setRoot(new VBox())` + `setController(...)`.

Ver `docs/ARQUITECTURA.md` para el detalle.

---

## 4. Rediseño visual v1.1.0

Se rediseñaron las cuatro pantallas prioritarias y se unificó el resto bajo la hoja maestra.

| Pantalla | Cambios principales |
|---|---|
| **Login** | Split-screen con póster real de Spider-Verse, overlay oscuro, panel blanco y foco dorado. Footer institucional. |
| **Registro** | Misma estética split-screen con Interstellar, formulario blanco, validación visual y acciones Cancelar/Crear cuenta. |
| **Panel principal** | Sidebar de 260 px con usuario y Cerrar sesión, banner cinematográfico, 4 KPI cards con chips P/F/B/Q, cartelera destacada, accesos rápidos y engranaje flotante. |
| **Cartelera / compra** | MovieCards de 240 px con póster completo y título/género/duración/clasificación sobre degradado; filtros HOY/MAÑANA/TODAS; selector de fecha de 160 px; mapa de asientos con scroll real; panel de detalle con sinopsis, sala, precio y tráiler. |

- **Tema oscuro por defecto** y **tema claro** completo, conmutables desde el engranaje del panel principal.
- Paleta: Navy `#070B1F` / `#0E1430`, Oro Kinal `#F49900`, Oro suave `#B8A839`, éxito `#15803D`, peligro `#B91C1C`.
- Tipografía **Segoe UI**; estilos compartidos en `cine-kinal-theme.css` y `LoginStyles.css`.
- Las reglas de los chips KPI se aplican con estilos inline por compatibilidad en runtime.
- Capturas finales tomadas desde el **`.exe` empaquetado**, no desde el IDE.

Archivos clave: `MovieCard.fxml`, `BuyTicketView.fxml`, `MainMenuView.fxml`, `LoginView.fxml`, `RegisterView.fxml`, `cine-kinal-theme.css`, `LoginStyles.css`, `ThemeManager.java`, `PosterLoader.java`.

---

## 5. Pruebas

| Comando | Resultado |
|---|---|
| `mvn -B clean compile` | ✅ BUILD SUCCESS (67 archivos fuente) |
| `mvn -B clean package` | ✅ BUILD SUCCESS, **73/73 pruebas verdes** |
| `regresion_cine.sql` | ✅ 14 verificaciones de integridad, exit 0 |

La suite completa se ejecutó antes del empaquetado; el script de distribución usa `-DskipTests` para reaprovechar el build ya validado.

Clases de prueba:

| Clase | Pruebas |
|---|---|
| `PermissionServiceTest` | 6 |
| `SessionTest` | 5 |
| `ValidationsTest` | 7 |
| `TicketServiceTest` | 4 |
| `EmployeeServiceTest` | 15 |
| `CustomerServiceTest` | 6 |
| `CashClosingServiceTest` | 10 |
| `RequestServiceTest` | 11 |
| `TicketModelTest` | 5 |
| `ActionTest` | 4 |
| **Total** | **73** |

---

## 6. Base de datos

- **Motor:** MySQL 8.0.46 local (compatible con 8.4).
- **Esquema:** 12 tablas, 3 índices, 31 procedimientos almacenados.
- **Scripts:** `database/` (ver `docs/ESQUEMA_BD.md`).
- **Regresión:** 14 verificaciones (asientos duplicados, totales de caja, huérfanos, rangos de jerarquía, etc.).
- **Demo de cartelera:** `database/08_datos_demo_cartelera.sql` es idempotente y crea funciones para **hoy y mañana** usando `CURDATE()`. Se ejecutó el 2026-12-11 y dejó 6 funciones para el 11 y 12 de diciembre.
- `sp_obtener_cartelera` filtra `fecha >= CURDATE()` y deduplica por película. Si la fecha cambia, hay que volver a ejecutar el script demo.

---

## 7. Pendientes

| Pendiente | Prioridad | Notas |
|---|---|---|
| Prueba de la app en un equipo limpio | Baja | Validar instalación desde cero con el MSI |
| Rediseño fino de las pantallas de Fase B | Baja | Ya heredan la hoja maestra; el pulido específico es opcional |
| Pulido de las tarjetas de "Cartelera destacada" | Baja | Funcionales y legibles; pueden crecer si se libera más espacio |
| Migración a MySQL 8.4 dedicado | Baja | El código y scripts son compatibles; solo cambia el motor local |
| Cobertura de pruebas de repositorios con BD real | Baja | Requiere entorno MySQL en CI |

### Artefactos de distribución

| Artefacto | Ruta | Tamaño |
|---|---|---|
| Fat JAR | `target/aplicacion-cine-solitario-gb2026256-1.1.0.jar` | ~17 MB |
| App-image `.exe` | `target/dist/app-image/CineKinal/CineKinal.exe` | ~0.5 MB lanzador + runtime (~164 MB total) |
| Instalador MSI | `target/dist-msi/CineKinal-1.1.0.msi` | ~69.6 MB |

**Prueba de humo del `.exe` empaquetado (2026-12-11):**

1. Arranque del `.exe`; proceso vivo y respondiendo.
2. Login con `duenio` / `admin123` sobre la BD real.
3. Panel principal maximizado con el título de producción `Cine Kinal · Sistema de Administración Cinematográfica`.
4. Navegación a **Cartelera**: pósters reales, selector de fecha, asientos y detalle.
5. Apertura de **Registro** desde el enlace del login.
6. Capturas de producción guardadas en `docs/capturas/`.

El lanzador de `jpackage` muestra dos procesos `CineKinal`; la ventana pertenece al proceso con `MainWindowHandle` distinto de cero. El proceso sin ventana es el lanzador.

---

## 8. Commits recientes

| Commit | Fase |
|---|---|
| `feat(ui): rediseñar login, panel principal, cartelera y registro con tema Kinal` | Rediseño v1.1.0 |
| `build: liberar version 1.1.0 con las fases de diseno completadas` | Fase 8 |
| `build: agregar icono de aplicacion al .exe y MSI con jpackage` | Fase 7 |
| `build: empaquetar JAR, app-image (.exe) y MSI instalador con jpackage` | Fase 6 |
| `docs: agregar README completo, estado actual y documentacion de arquitectura` | Fase 5 |
| `feat: agregar script de regresion SQL y documentacion del esquema de BD` | Fase 4 |
| `test: agregar 73 pruebas unitarias para servicios, modelos y utilidades con JUnit 5` | Fase 3 |
| `feat: configuracion externa mediante application.properties y variables de entorno` | Fase 2 |
| `build: migrar de Ant/NetBeans a Maven con estructura estandar` | Fase 1 |

---

## 9. Veredicto

La aplicación está **funcionalmente completa** y con el **rediseño final v1.1.0** para su alcance académico y de portafolio:

- Compila con Maven (67 fuentes) y tiene **73 pruebas unitarias verdes**.
- El esquema de BD se instala con un script, se valida con regresión y tiene datos demo de cartelera.
- El rediseño cubre las cuatro pantallas prioritarias y el tema claro/oscuro.
- Se generan fat JAR, app-image `.exe` y MSI v1.1.0; el `.exe` se validó de punta a punta con login, panel, cartelera y registro.
- La documentación cubre instalación, arquitectura, esquema, empaquetado, estado y capturas de producción.

Los pendientes restantes son de validación en entorno limpio y pulido opcional; no bloquean el uso ni la entrega del portafolio.
