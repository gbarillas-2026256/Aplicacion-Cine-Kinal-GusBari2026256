# Estado actual del proyecto — Cine Kinal

**Fecha:** 2026-12-13<br>
**Versión:** 1.1.3 (carrusel con respaldo local + ajustes de interfaz)<br>
**Repositorio:** `https://github.com/gbarillas-2026256/Aplicacion-Cine-Kinal-GusBari2026256`<br>
**Rama:** `main` (v1.1.3 integrada desde `fix/carrusel-fallback-v113`)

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
| Ajustes de interfaz v1.1.0 (login fullscreen, tablas al ancho, solicitudes oscuras) | ✅ Completo | `LoginView.fxml`, `LoginStyles.css`, 18 FXML con `CONSTRAINED_RESIZE_POLICY`, clase `tabla-generica` |
| Ajustes de interfaz v1.1.1 (tablas centradas con separadores, login oscuro con carrusel) | ✅ Completo | `cine-kinal-theme.css`, `LoginView.fxml`, `LoginStyles.css`, `LoginController` |
| Créditos de autoría y acceso al CV v1.1.1 | ✅ Completo | `LoginView.fxml`, `RegisterView.fxml`, `MainMenuView.fxml`, `MainMenuController` |
| Ajustes de interfaz v1.1.2 (carrusel full-panel, logo corregido, registro fullscreen oscuro) | ✅ Completo | `PosterCarousel`, `LoginView.fxml`, `RegisterView.fxml`, `LoginStyles.css`, `MainMenuView.fxml`, `ViewFactory` |
| Respaldo local del carrusel v1.1.3 | ✅ Completo | `PosterCarousel`, pósters locales de `resources/imagenes/posters/` |
| Tema oscuro por defecto + tema claro | ✅ Completo | `ThemeManager`, `cine-kinal-theme.css`, engranaje ⚙ del panel |
| Pósters e imágenes reales | ✅ Completo | `PosterLoader`, `resources/imagenes/posters/`, banners |
| Datos demo de cartelera | ✅ Completo | `database/08_datos_demo_cartelera.sql` |
| Capturas de producción | ✅ Completo | `docs/capturas/` (login y registro oscuros con carrusel a todo el panel y logo corregido, menú con chip CV, cartelera, solicitudes centradas, mis solicitudes, tema claro) |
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

## 4. Rediseño visual v1.1.0 + ajustes v1.1.1, v1.1.2 y v1.1.3

Se rediseñaron las cuatro pantallas prioritarias y se unificó el resto bajo la hoja maestra.

| Pantalla | Cambios principales |
|---|---|
| **Login** | Pantalla completa en modo oscuro con carrusel de pósters que llena el panel visual de extremo a extremo, panel navy y foco dorado. El stage se maximiza y el contenedor ocupa todo el viewport. Footer con créditos de autoría. |
| **Registro** | Misma estética split-screen con el mismo carrusel, formulario oscuro a pantalla completa (sin tarjeta), validación visual, acciones Cancelar/Crear cuenta y créditos de autoría en el footer. |
| **Panel principal** | Sidebar de 260 px con usuario y Cerrar sesión, chip `CV` y encabezado clicable para abrir el portafolio, banner cinematográfico, 4 KPI cards con chips P/F/B/Q, cartelera destacada, accesos rápidos y engranaje flotante. |
| **Cartelera / compra** | MovieCards de 240 px con póster completo y título/género/duración/clasificación sobre degradado; filtros HOY/MAÑANA/TODAS; selector de fecha de 160 px; mapa de asientos con scroll real; panel de detalle con sinopsis, sala, precio y tráiler. |

- **Tema oscuro por defecto** y **tema claro** completo, conmutables desde el engranaje del panel principal.
- Paleta: Navy `#070B1F` / `#0E1430`, Oro Kinal `#F49900`, Oro suave `#B8A839`, éxito `#15803D`, peligro `#B91C1C`.
- Tipografía **Segoe UI**; estilos compartidos en `cine-kinal-theme.css` y `LoginStyles.css`.
- Las reglas de los chips KPI se aplican con estilos inline por compatibilidad en runtime.
- Capturas de la v1.1.3 generadas desde la aplicación con datos reales; el `.exe` se valida por separado con el smoke test documentado en `docs/EMPAQUETADO.md`.

Archivos clave: `MovieCard.fxml`, `BuyTicketView.fxml`, `MainMenuView.fxml`, `LoginView.fxml`, `RegisterView.fxml`, `cine-kinal-theme.css`, `LoginStyles.css`, `ThemeManager.java`, `PosterLoader.java`.

### Ajustes de interfaz aplicados (cierre v1.1.0)

- **Login a pantalla completa:** `LoginView.fxml` usa el contenedor `login-card-fullscreen`; `LoginStyles.css` elimina radio, borde y sombra del contenedor; `ViewFactory` maximiza Login y Registro, y reserva el modo diálogo solo para ventanas auxiliares. El login ocupa todo el viewport (captura `docs/capturas/login.png`).
- **Tablas al ancho disponible:** las **18** `TableView` de 10 FXML declaran `columnResizePolicy = CONSTRAINED_RESIZE_POLICY`. Se verificó en runtime en tablas simples y con pestañas; el hueco derecho desapareció.
- **Solicitudes y Mis solicitudes oscuras:** ambas tablas reciben `tabla-generica`; también se aplicó a las dos tablas de Corte de caja. Fondo navy, texto claro, filas zebra y bordes coherentes (capturas `solicitudes.png` y `mis-solicitudes.png`).
- **Tema claro documentado:** no se creó `dark-theme.css`; las sobrescrituras del tema claro viven en `cine-kinal-theme.css` bajo `.root.light-theme`. Se documenta aquí para cerrar la desviación.
- **Sidebar auditado:** el panel usa solo texto, sin emoji pictórico, para evitar dependencias de fuentes; los chips KPI mantienen las letras P/F/B/Q. Coherente con la restricción de Fase A.
- **Empaquetado:** `jpackage` marca la app-image como solo lectura y el pipeline hardware dejaba la escena inicial en blanco. El script limpia `dist`/`dist-msi` antes de recompilar y aplica `-Dglass.win.uiScale=1.0` y `-Dprism.order=sw` a la app-image y al MSI.
- **Fase B:** el pulido fino de compra, corte de caja, usuarios, reportes y perfil sigue pendiente de baja prioridad; no bloquea la entrega.

### Ajustes de interfaz aplicados (v1.1.1)

- **Tablas centradas con separadores:** `.tabla-generica .table-cell` y las clases de tabla de `cine-kinal-theme.css` usan `-fx-alignment: CENTER` y bordes verticales; se verificó en Solicitudes pendientes y Mis solicitudes con capturas actualizadas.
- **Login oscuro con carrusel:** `LoginController` consulta `sp_obtener_cartelera()` al inicializar, deduplica pósters por película, alterna cada 5 s con fade de 650/850 ms y usa una conexión JDBC aislada para no compartir la conexión singleton con la autenticación.
- **Créditos:** login y registro muestran `© 2026 — Gustavo Barillas` y `Cine Kinal — Todos los derechos reservados`.
- **Acceso al CV:** el encabezado y el chip `CV` del sidebar abren `Gustavo-Barillas-CV-ES.pdf`; si no existe, prueban la versión EN, `index.html` y la carpeta de `PORTAFOLIOS`. El clic se verificó en runtime.
- **Capturas:** `docs/capturas/` se regeneró con el login oscuro, el panel con chip CV en ambos temas, el registro con créditos y las tablas centradas.

### Ajustes de interfaz aplicados (v1.1.2)

- **Carrusel compartido a todo el panel:** `PosterCarousel` centraliza la carga y el ciclo de pósters para Login y Registro. Los `ImageView` usan `preserveRatio="false"` con `fitWidth`/`fitHeight` ligados al panel para cubrirlo de extremo a extremo, sin laterales navy vacíos, conservando el overlay y los textos.
- **Registro fullscreen oscuro:** `RegisterView.fxml` elimina la tarjeta y usa el layout split-screen a pantalla completa con `btn-outline-gold`; `ViewFactory` abre Registro maximizado, igual que Login.
- **Logo corregido:** se copió `cine_kinal_logo.png` a `resources/org/cinekinal/system/imagenes/` y ambos FXML lo referencian. El chip del formulario pasó de fondo blanco a navy con borde dorado para que el logo blanco/dorado transparente se vea nítido; el logo del sidebar del menú usa la misma ruta y el superior creció a 36 px.
- **Fondo estático retirado:** se eliminaron las referencias CSS a los backdrops de Spider-Verse e Interstellar; el panel visual usa un degradado navy y el carrusel como única imagen.
- **Capturas:** `docs/capturas/login.png` y `registro.png` se regeneraron a 1366×768 con el carrusel llenando el panel y el logo visible.

### Ajustes de interfaz aplicados (v1.1.3)

- **Respaldo local del carrusel:** cuando `sp_obtener_cartelera()` devuelve una lista vacía o falla la consulta, `PosterCarousel` construye tres slides con los pósters locales del catálogo (Spider-Verse, Interstellar y Evangelion). El panel visual nunca queda vacío y el ciclo de 5 s sigue funcionando.
- **Motivo del ajuste:** el script `database/08_datos_demo_cartelera.sql` crea funciones solo para `CURDATE()` y `CURDATE()+1`; al pasar esos días, el login se quedaba sin cartelera. El respaldo local desacopla la estética del login de la vigencia de los datos demo.
- **Verificación:** con una lista vacía simulada se crearon 3 slides y se mostró Spider-Verse; con la BD recargada, el `.exe` v1.1.3 mostró el carrusel real (Spider-Verse, Interstellar y Evangelion).

---

## 5. Pruebas

| Comando | Resultado |
|---|---|
| `mvn -B clean compile` | ✅ BUILD SUCCESS (68 archivos fuente) |
| `mvn -B clean package` | ✅ BUILD SUCCESS, **73/73 pruebas verdes** |
| `regresion_cine.sql` | ✅ 14 verificaciones de integridad, exit 0 |

La suite completa se ejecutó antes del empaquetado (`mvn -B test`, 73/73); el script de distribución usa `-DskipTests` para reaprovechar el build ya validado.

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
| Fat JAR | `target/aplicacion-cine-solitario-gb2026256-1.1.3.jar` | ~17.2 MB |
| App-image `.exe` | `target/dist/app-image/CineKinal/CineKinal.exe` | ~0.5 MB lanzador + runtime (~165 MB total) |
| Instalador MSI | `target/dist-msi/CineKinal-1.1.3.msi` | ~69.8 MB |

**Prueba de humo del `.exe` empaquetado (2026-12-13, v1.1.3):**

1. Arranque del `.exe`; se detectaron dos procesos `CineKinal` (lanzador + aplicación), con la ventana `Cine Kinal · Sistema de Administración Cinematográfica` y estado `Responding`.
2. Cierre controlado al finalizar la prueba, sin procesos residuales.
3. Verificación funcional de las vistas v1.1.3 con datos reales (fat JAR y sesiones `duenio` / `Gus1`): login y registro oscuros con carrusel a todo el panel y logo corregido, respaldo local del carrusel sin cartelera, panel con chip CV en tema oscuro y claro, Solicitudes pendientes y Mis solicitudes con celdas centradas y separadores verticales.
4. El clic en el nombre del usuario abrió `Gustavo-Barillas-CV-ES.pdf` en el visor del sistema (verificado en runtime).
5. `mvn -B test`: **73/73 pruebas verdes**; JAR, app-image y MSI 1.1.3 generados.
6. Capturas actualizadas en `docs/capturas/`.
7. Nota: en esta máquina la app-image requiere `-Dprism.order=sw`; sin esa opción la ventana aparece pero la escena inicial queda blanca. El script ya la aplica.

El lanzador de `jpackage` muestra dos procesos `CineKinal`; la ventana pertenece al proceso con `MainWindowHandle` distinto de cero. El proceso sin ventana es el lanzador.

---

## 8. Commits recientes

| Commit | Fase |
|---|---|
| `fix(ui): respaldo local del carrusel cuando no hay cartelera` | Ajustes v1.1.3 |
| `fix(ui): carrusel a todo el panel, logo corregido y registro fullscreen oscuro` | Ajustes de interfaz v1.1.2 |
| `feat(ui): login oscuro con carrusel, creditos, CV y tablas centradas` | Ajustes de interfaz v1.1.1 |
| `fix(ui): login a pantalla completa y tablas ajustadas al ancho con tema oscuro` | Ajustes de interfaz v1.1.0 |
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

La aplicación está **funcionalmente completa** y con el **rediseño final v1.1.3** para su alcance académico y de portafolio:

- Compila con Maven (68 fuentes) y tiene **73 pruebas unitarias verdes**.
- El esquema de BD se instala con un script, se valida con regresión y tiene datos demo de cartelera.
- El rediseño cubre las cuatro pantallas prioritarias, el tema claro/oscuro y los ajustes v1.1.3 (carrusel a todo el panel en Login y Registro con respaldo local, logo corregido, registro fullscreen oscuro, tablas centradas con separadores, créditos y acceso al CV).
- Se generan fat JAR, app-image `.exe` y MSI v1.1.3; el `.exe` se validó de punta a punta con login y registro oscuros, carrusel con cartelera real y con respaldo local, panel con acceso al CV, cartelera y solicitudes pendientes y mis solicitudes.
- La documentación cubre instalación, arquitectura, esquema, empaquetado, estado y capturas de producción.

Los pendientes restantes son de validación en entorno limpio y pulido opcional; no bloquean el uso ni la entrega del portafolio.
