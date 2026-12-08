# Arquitectura — Cine Kinal

## 1. Vista general

Aplicación de escritorio JavaFX organizada en capas, sin frameworks de persistencia. Toda la interacción con MySQL pasa por procedimientos almacenados invocados con JDBC.

```
┌────────────────────────────────────────────────────────────┐
│                        JavaFX UI                            │
│  FXML (17 vistas) + CSS (5 hojas) + Controllers (17)       │
└───────────────────────────┬────────────────────────────────┘
                            │ eventos FXML
┌───────────────────────────▼────────────────────────────────┐
│                      Servicios (6)                          │
│  TicketService, EmployeeService, CustomerService,           │
│  CashClosingService, RequestService, PermissionService      │
└───────────────────────────┬────────────────────────────────┘
                            │ llamadas de negocio
┌───────────────────────────▼────────────────────────────────┐
│                    Repositorios (11)                        │
│  Db (helper JDBC) + un repositorio por agregado             │
└───────────────────────────┬────────────────────────────────┘
                            │ JDBC + CallableStatement
┌───────────────────────────▼────────────────────────────────┐
│                     MySQL (31 SPs)                          │
│  Tablas, índices, llaves foráneas y restricciones UNIQUE    │
└────────────────────────────────────────────────────────────┘
```

---

## 2. Paquetes

| Paquete | Responsabilidad |
|---|---|
| `org.cinekinal.system` | Punto de entrada (`ClasePrincipal`) |
| `org.cinekinal.system.config` | `AppConfig` (properties + env) y `ConexionDB` (singleton JDBC) |
| `org.cinekinal.system.controller` | Controladores FXML; validan entrada y orquestan servicios |
| `org.cinekinal.system.model` | Entidades y enums de dominio |
| `org.cinekinal.system.repository` | Acceso a datos con `Db` (list/one/update) |
| `org.cinekinal.system.service` | Reglas de negocio y traducción de errores a estados |
| `org.cinekinal.system.utils` | Sesión, validaciones, QR, escenas, alertas, tráiler |

---

## 3. Patrones

### 3.1 Singleton
- `ConexionDB.getInstanciaConexionDB()` — una única conexión JDBC con reconexión automática.
- `SceneManager.getInstanciaSceneManager()` — maneja el `Stage` principal.
- `AppConfig.getInstance()` — una única instancia de configuración.

### 3.2 Repositorio
Cada agregado tiene su repositorio. El helper `Db` centraliza:
- `Db.list(sql, mapper, params...)` → `List<T>`
- `Db.one(sql, mapper, params...)` → `T` o `null`
- `Db.update(sql, params...)` → filas afectadas

Los repositorios invocan procedimientos (`{call sp_...}`) o SQL directo cuando aplica.

### 3.3 Inyección por constructor
Los servicios exponen dos constructores:

```java
public TicketService() {
    this(new TicketRepository());       // produccion
}

public TicketService(TicketRepository repo) {
    this.ticketRepo = repo;             // pruebas con Mockito
}
```

### 3.4 Resultados tipados
Las operaciones de negocio devuelven enums en lugar de lanzar excepciones al UI:

- `TicketPurchaseStatus`: `PURCHASE_COMPLETED`, `SEAT_ALREADY_SOLD`, `PURCHASE_ERROR`.
- `EmployeeRegistrationStatus` / `CustomerRegistrationStatus`.
- `CashClosingSaveStatus`.
- `AttemptResult`: `EXECUTED`, `REQUESTED`, `UNAUTHORIZED`.

---

## 4. Flujo de autenticación

```
LoginController.onLogin()
        │
        ├─► EmployeeService.login(usuario, password)
        │       └─► sp_login_empleado ─► Employee o null
        │
        └─► CustomerService.login(usuario, password)
                └─► sp_login_cliente ─► Customer o null
                        │
                        ▼
              Session.loginAsEmployee / loginAsCustomer
                        │
                        ▼
              ViewFactory.viewMainMenu()
```

`Session` es estático y guarda el usuario activo. `PermissionService` decide qué acciones puede ver/ejecutar cada empleado según `Action` y su `nivel_jerarquico`.

---

## 5. Flujo de compra de boleto

```
BuyTicketController
  ├─ ShowtimeRepository.getBillboard()          → cartelera
  ├─ SeatRepository.getByTheater(idSala)        → mapa de asientos
  ├─ TicketRepository.getOccupiedSeats(idFunc)  → asientos ocupados
  │
  ├─ onBuy()
  │    ├─ confirmPurchase() (Alert)
  │    ├─ promptCardData() (validación de tarjeta)
  │    ├─ TicketService.purchase(...)
  │    │      └─ sp_comprar_boleto → UNIQUE(id_funcion, id_asiento)
  │    │             ├─ éxito → PURCHASE_COMPLETED
  │    │             ├─ duplicate key → SEAT_ALREADY_SOLD
  │    │             └─ otro error → PURCHASE_ERROR
  │    └─ QRCodeGenerator.generate(...) → boleto con QR
  │
  └─ onNewPurchase() → vuelve al panel de selección
```

La restricción `uq_boletos_asiento_funcion` es la garantía final contra doble venta, incluso con dos cajas vendiendo a la vez.

---

## 6. Flujo de solicitudes y jerarquía

`Action` define dos niveles:

- `visibleLevel`: desde qué jerarquía la acción es visible.
- `freeLevel`: desde qué jerarquía se puede ejecutar sin aprobación.

`RequestService.attempt(empleado, accion, motivo, accionDirecta)`:

1. Si no puede ver la acción → `UNAUTHORIZED`.
2. Si puede ejecutarla directamente → ejecuta el `Runnable` → `EXECUTED`.
3. Si la ve pero no puede ejecutarla → crea solicitud → `REQUESTED`.

Las solicitudes se aprueban/rechazan con `sp_responder_solicitud`.

---

## 7. Configuración y entorno

`AppConfig` resuelve cada valor en este orden:

1. Variable de entorno (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`).
2. `application.properties` en el classpath.
3. Valor por defecto del código.

La URL JDBC se construye como `jdbc:mysql://host:puerto/base`.

---

## 8. Manejo de errores

- Los repositorios lanzan `RuntimeException` con la causa SQL original.
- Los servicios capturan y traducen:
  - `SQLIntegrityConstraintViolationException` + nombre de índice único → estado específico (usuario/correo duplicado, asiento vendido).
  - Cualquier otra excepción → estado genérico de error o valor seguro (`null`, lista vacía, ceros).
- Los controladores muestran mensajes con `AlertInformation` (nunca stack traces al usuario).

---

## 9. Pruebas

- **JUnit 5** para lógica de negocio.
- **Mockito** para simular repositorios (los servicios reciben el repositorio por constructor).
- **Surefire** configurado con el agente de Mockito para evitar warnings en Java 21.
- Pruebas de humo de modelos y enums.

Comando:

```powershell
mvn -B test
```

---

## 10. Decisiones de diseño

| Decisión | Motivo |
|---|---|
| JDBC + procedimientos en vez de JPA | El proyecto original ya usaba SPs; se mantiene el rendimiento y la lógica centralizada en MySQL |
| JavaFX + FXML | Separación vista/controlador y estilos con CSS |
| UUID como PK | Evita colisiones y facilita el contenido del QR |
| Baja lógica (`activa`, `activo`) | Conserva historial de películas y empleados |
| Enums de resultado | Evita excepciones cruzando la capa UI |
| Inyección por constructor | Pruebas unitarias sin base de datos |
