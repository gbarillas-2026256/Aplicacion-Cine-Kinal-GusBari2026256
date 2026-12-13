# Empaquetado para Windows — Cine Kinal

Este documento describe cómo generar los tres artefactos de distribución:

| Artefacto | Ruta | Tamaño aprox. |
|---|---|---|
| Fat JAR ejecutable | `target/aplicacion-cine-solitario-gb2026256-1.1.2.jar` | 17.2 MB |
| App-image con `.exe` | `target/dist/app-image/CineKinal/CineKinal.exe` | 165 MB (incluye runtime) |
| Instalador MSI | `target/dist-msi/CineKinal-1.1.2.msi` | 69.8 MB |

---

## 1. Requisitos

| Herramienta | Versión probada | Notas |
|---|---|---|
| JDK | 21.0.9 | Debe incluir `jpackage.exe` (viene con el JDK completo) |
| Maven | 3.10.1 | |
| WiX Toolset | 3.14 | Necesario solo para generar el MSI (`candle.exe` y `light.exe`) |

WiX Toolset se instala desde <https://github.com/wixtoolset/wix3/releases>. El script de empaquetado agrega automáticamente `C:\Program Files (x86)\WiX Toolset v3.14\bin` al `PATH` si existe.

---

## 2. Generación automática (recomendada)

Desde la raíz del proyecto:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/package-windows.ps1
```

El script realiza los cinco pasos:

1. `mvn clean package -DskipTests` → fat JAR con dependencias. Antes del build libera los artefactos de solo lectura que deja `jpackage` en `target/dist` y `target/dist-msi`, para que `mvn clean` pueda recompilar en reempaquetados.
2. Prepara `target/package-input/` con solo el fat JAR.
3. Localiza `jpackage.exe` (usa `JAVA_HOME` o `C:\Program Files\Java\jdk-21`).
4. Genera la app-image con `jpackage --type app-image` y las opciones `-Dglass.win.uiScale=1.0` y `-Dprism.order=sw`.
5. Genera el MSI con `jpackage --type msi` (menú inicio, acceso directo y selector de carpeta) con las mismas opciones de renderizado.

---

## 3. Generación manual

### 3.1 Fat JAR

```powershell
mvn clean package -DskipTests
```

El `maven-shade-plugin` produce el uber-JAR e incluye las librerías nativas de JavaFX (`.dll`) extraídas de los artefactos con clasificador `win`.

### 3.2 App-image (`.exe`)

```powershell
jpackage `
  --type app-image `
  --name "CineKinal" `
  --app-version "1.1.2" `
  --vendor "Gustavo Barillas" `
  --description "Sistema de Administracion Cinematografica" `
  --input "target/package-input" `
  --main-jar "aplicacion-cine-solitario-gb2026256-1.1.2.jar" `
  --main-class "org.cinekinal.system.Launcher" `
  --icon "scripts/cine_kinal_logo.ico" `
  --java-options "-Dglass.win.uiScale=1.0" `
  --java-options "-Dprism.order=sw" `
  --dest "target/dist/app-image"
```

### 3.3 Instalador MSI

```powershell
$env:Path = "C:\Program Files (x86)\WiX Toolset v3.14\bin;$env:Path"

jpackage `
  --type msi `
  --name "CineKinal" `
  --app-version "1.1.2" `
  --vendor "Gustavo Barillas" `
  --description "Sistema de Administracion Cinematografica" `
  --input "target/package-input" `
  --main-jar "aplicacion-cine-solitario-gb2026256-1.1.2.jar" `
  --main-class "org.cinekinal.system.Launcher" `
  --icon "scripts/cine_kinal_logo.ico" `
  --java-options "-Dglass.win.uiScale=1.0" `
  --java-options "-Dprism.order=sw" `
  --dest "target/dist-msi" `
  --win-menu `
  --win-shortcut `
  --win-dir-chooser
```

---

## 4. Icono de la aplicación

El ejecutable y el instalador llevan el logo de Cine Kinal en lugar del icono genérico de Java.

| Recurso | Ruta | Propósito |
|---|---|---|
| Logo fuente | `src/main/resources/org/cinekinal/system/resources/imagenes/eva/cine_kinal_logo.png` | Imagen original (456×547) |
| Generador | `scripts/make_icon.py` | Convierte el PNG en un ICO cuadrado y multi-resolución |
| Icono final | `scripts/cine_kinal_logo.ico` | Resoluciones 16, 24, 32, 48, 64, 128 y 256 px |

### Generar el icono

Requiere Pillow:

```powershell
python -m pip install pillow
python scripts/make_icon.py
```

El script centra el logo vertical en un lienzo cuadrado transparente (para que no se deforme) y guarda el `.ico` con todas las resoluciones.

### Aplicarlo con jpackage

Los comandos de app-image y MSI reciben:

```powershell
--icon "scripts/cine_kinal_logo.ico"
```

`jpackage` incrusta el icono en `CineKinal.exe` y lo usa en los accesos directos y en Agregar o quitar programas.

### Verificar el icono

```powershell
Add-Type -AssemblyName System.Drawing
$exe = (Resolve-Path "target/dist/app-image/CineKinal/CineKinal.exe").Path
$icon = [System.Drawing.Icon]::ExtractAssociatedIcon($exe)
$icon.ToBitmap().Save("icono-extraido.png", [System.Drawing.Imaging.ImageFormat]::Png)
$icon.Dispose()
```

El PNG extraído debe mostrar el logo de Cine Kinal.

---

## 5. Clase `Launcher` (detalle técnico)

El JAR ejecutable **no** usa `ClasePrincipal` como clase principal, sino `org.cinekinal.system.Launcher`:

```java
public final class Launcher {
    public static void main(String[] args) {
        ClasePrincipal.main(args);
    }
}
```

**Motivo:** cuando JavaFX se carga desde el classpath (fat JAR) y la clase principal extiende `javafx.application.Application`, la JVM aborta con:

```
Error: JavaFX runtime components are missing, and are required to run this application
```

Delegar en una clase que no extiende `Application` evita esa validación del launcher. Es el patrón estándar para aplicaciones JavaFX no modulares empaquetadas como uber-JAR.

La advertencia `Unsupported JavaFX configuration: classes were loaded from 'unnamed module'` es esperada y no afecta el funcionamiento.

---

## 6. Verificación

### 6.1 Fat JAR

```powershell
java -jar target/aplicacion-cine-solitario-gb2026256-1.1.2.jar
```

Debe abrir la pantalla de login.

### 6.2 App-image

```powershell
Start-Process "target/dist/app-image/CineKinal/CineKinal.exe"
```

Prueba de humo automatizada (debe existir al menos un proceso con ventana principal después de 12 segundos):

```powershell
Start-Process "target/dist/app-image/CineKinal/CineKinal.exe"
Start-Sleep -Seconds 12
$procs = Get-Process CineKinal -ErrorAction SilentlyContinue
if (-not $procs) { throw "La app se cerro inesperadamente" }
$window = $procs | Where-Object { $_.MainWindowHandle -ne 0 }
if (-not $window) { throw "No se detecto la ventana principal" }
$procs | Stop-Process -Force
```

### 6.3 MSI

```powershell
Start-Process "target/dist-msi/CineKinal-1.1.2.msi"
```

El instalador solicita la carpeta destino y crea accesos directos en el menú de inicio y en el escritorio.

---

## 7. Notas

- La base de datos **no** se incluye en el instalador: debe existir MySQL local y haberse ejecutado `database/cine_db_completo.sql`.
- La configuración se puede ajustar con variables de entorno (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`) sin recompilar.
- Los artefactos de `target/` no se versionan (ver `.gitignore`); se regeneran con el script.
- `jpackage` marca el lanzador `CineKinal.exe` de la app-image como **solo lectura**; el script limpia `target/dist` y `target/dist-msi` antes de recompilar.
- En esta máquina el pipeline gráfico por hardware de la app-image dejaba la escena inicial sin pintar (ventana blanca). `-Dprism.order=sw` fuerza renderizado software estable y se aplica tanto a la app-image como al MSI.
- Si ejecutas `mvn clean` manualmente, cierra antes la app (`CineKinal`) para liberar los archivos de `target`.
