# Estado actual del proyecto — Cine Kinal

**Fecha:** 2026-12-07  
**Versión:** 1.0.1  
**Repositorio:** `https://github.com/gbarillas-2026256/Aplicacion-Cine-Kinal-GusBari2026256`  
**Rama:** `main`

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

Ver `docs/ARQUITECTURA.md` para el detalle.

---

## 4. Pruebas

| Comando | Resultado |
|---|---|
| `mvn -B clean compile` | ✅ BUILD SUCCESS (60 archivos fuente) |
| `mvn -B test` | ✅ **73/73 pruebas verdes** |
| `regresion_cine.sql` | ✅ 14 verificaciones de integridad, exit 0 |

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

## 5. Base de datos

- **Motor:** MySQL 8.0.46 local (compatible con 8.4).
- **Esquema:** 12 tablas, 3 índices, 31 procedimientos almacenados.
- **Scripts:** `database/` (ver `docs/ESQUEMA_BD.md`).
- **Regresión:** 14 verificaciones (asientos duplicados, totales de caja, huérfanos, rangos de jerarquía, etc.).

---

## 6. Pendientes

| Pendiente | Prioridad | Notas |
|---|---|---|
| Prueba de la app en un equipo limpio | Baja | Validar instalación desde cero con el MSI |
| Capturas de pantalla en el README | Baja | Mejora para portafolio |
| Migración a MySQL 8.4 dedicado | Baja | El código y scripts son compatibles; solo cambia el motor local |
| Cobertura de pruebas de repositorios con BD real | Baja | Requiere entorno MySQL en CI |

### Artefactos de distribución

| Artefacto | Ruta | Tamaño |
|---|---|---|
| Fat JAR | `target/aplicacion-cine-solitario-gb2026256-1.0.1.jar` | ~16 MB |
| App-image `.exe` | `target/dist/app-image/CineKinal/CineKinal.exe` | ~164 MB (con runtime) |
| Instalador MSI | `target/dist-msi/CineKinal-1.0.1.msi` | ~68 MB |

Prueba de humo: `CineKinal.exe` inicia y permanece activo (verificado con proceso vivo tras 10 segundos).

---

## 7. Commits recientes

| Commit | Fase |
|---|---|
| `build: agregar icono de aplicacion al .exe y MSI con jpackage` | Fase 7 |
| `build: empaquetar JAR, app-image (.exe) y MSI instalador con jpackage` | Fase 6 |
| `docs: agregar README completo, estado actual y documentacion de arquitectura` | Fase 5 |
| `feat: agregar script de regresion SQL y documentacion del esquema de BD` | Fase 4 |
| `test: agregar 73 pruebas unitarias para servicios, modelos y utilidades con JUnit 5` | Fase 3 |
| `feat: configuracion externa mediante application.properties y variables de entorno` | Fase 2 |
| `build: migrar de Ant/NetBeans a Maven con estructura estandar` | Fase 1 |

---

## 8. Veredicto

La aplicación está **funcionalmente completa** para su alcance académico y de portafolio:

- Compila con Maven.
- Tiene 73 pruebas unitarias verdes.
- El esquema de BD se instala con un script y se valida con regresión.
- La configuración ya no está hardcodeada en el código Java.
- Se generan fat JAR, app-image `.exe` y MSI.
- La documentación cubre instalación, arquitectura, esquema, empaquetado y estado.

Los pendientes restantes son de validación en entorno limpio y mejoras de portafolio (capturas); no bloquean el uso de la aplicación.
