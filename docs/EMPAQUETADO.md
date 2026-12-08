# Empaquetado para Windows — Cine Kinal

Este documento describe cómo generar los tres artefactos de distribución:

| Artefacto | Ruta | Tamaño aprox. |
|---|---|---|
| Fat JAR ejecutable | `target/aplicacion-cine-solitario-gb2026256-1.0.0.jar` | 16 MB |
| App-image con `.exe` | `target/dist/app-image/CineKinal/CineKinal.exe` | 164 MB (incluye runtime) |
| Instalador MSI | `target/dist-msi/CineKinal-1.0.0.msi` | 68 MB |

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

1. `mvn clean package -DskipTests` → fat JAR con dependencias.
2. Prepara `target/package-input/` con solo el fat JAR.
3. Localiza `jpackage.exe` (usa `JAVA_HOME` o `C:\Program Files\Java\jdk-21`).
4. Genera la app-image con `jpackage --type app-image`.
5. Genera el MSI con `jpackage --type msi` (menú inicio, acceso directo y selector de carpeta).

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
  --app-version "1.0.0" `
  --vendor "Gustavo Barillas" `
  --description "Sistema de Administracion Cinematografica" `
  --input "target/package-input" `
  --main-jar "aplicacion-cine-solitario-gb2026256-1.0.0.jar" `
  --main-class "org.cinekinal.system.Launcher" `
  --dest "target/dist/app-image"
```

### 3.3 Instalador MSI

```powershell
$env:Path = "C:\Program Files (x86)\WiX Toolset v3.14\bin;$env:Path"

jpackage `
  --type msi `
  --name "CineKinal" `
  --app-version "1.0.0" `
  --vendor "Gustavo Barillas" `
  --description "Sistema de Administracion Cinematografica" `
  --input "target/package-input" `
  --main-jar "aplicacion-cine-solitario-gb2026256-1.0.0.jar" `
  --main-class "org.cinekinal.system.Launcher" `
  --dest "target/dist-msi" `
  --win-menu `
  --win-shortcut `
  --win-dir-chooser
```

---

## 4. Clase `Launcher` (detalle técnico)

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

## 5. Verificación

### 5.1 Fat JAR

```powershell
java -jar target/aplicacion-cine-solitario-gb2026256-1.0.0.jar
```

Debe abrir la pantalla de login.

### 5.2 App-image

```powershell
Start-Process "target/dist/app-image/CineKinal/CineKinal.exe"
```

Prueba de humo automatizada (el proceso debe seguir vivo tras 10 segundos):

```powershell
$p = Start-Process "target/dist/app-image/CineKinal/CineKinal.exe" -PassThru
Start-Sleep -Seconds 10
if ($p.HasExited) { throw "La app se cerro inesperadamente" }
Stop-Process -Id $p.Id -Force
```

### 5.3 MSI

```powershell
Start-Process "target/dist-msi/CineKinal-1.0.0.msi"
```

El instalador solicita la carpeta destino y crea accesos directos en el menú de inicio y en el escritorio.

---

## 6. Notas

- La base de datos **no** se incluye en el instalador: debe existir MySQL local y haberse ejecutado `database/cine_db_completo.sql`.
- La configuración se puede ajustar con variables de entorno (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`) sin recompilar.
- Los artefactos de `target/` no se versionan (ver `.gitignore`); se regeneran con el script.
- Si `mvn clean` falla porque `CineKinal.exe` está en uso, cierra la aplicación y ejecuta de nuevo el script.
