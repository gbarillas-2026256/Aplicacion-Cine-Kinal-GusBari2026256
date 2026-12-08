package org.cinekinal.system.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuracion centralizada de la aplicacion.
 *
 * <p>Lee los valores desde {@code application.properties} (classpath) y permite
 * sobrescribirlos con variables de entorno. Las variables de entorno siempre
 * tienen prioridad sobre el archivo de propiedades.</p>
 *
 * <p>Variables de entorno soportadas: {@code DB_HOST}, {@code DB_PORT},
 * {@code DB_NAME}, {@code DB_USER}, {@code DB_PASSWORD}.</p>
 */
public final class AppConfig {

    private static final String PROPERTIES_FILE = "/application.properties";
    private static AppConfig instance;

    private final Properties properties;

    private AppConfig() {
        properties = new Properties();
        try (InputStream in = AppConfig.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar " + PROPERTIES_FILE, e);
        }
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    private String resolve(String envKey, String propKey, String defaultValue) {
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        String propValue = properties.getProperty(propKey);
        if (propValue != null && !propValue.isBlank()) {
            return propValue;
        }
        return defaultValue;
    }

    public String getDbHost() {
        return resolve("DB_HOST", "db.host", "localhost");
    }

    public int getDbPort() {
        String value = resolve("DB_PORT", "db.port", "3306");
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 3306;
        }
    }

    public String getDbName() {
        return resolve("DB_NAME", "db.name", "cine_db_gb2026256_in4av");
    }

    public String getDbUser() {
        return resolve("DB_USER", "db.user", "IN4AV");
    }

    public String getDbPassword() {
        return resolve("DB_PASSWORD", "db.password", "");
    }

    /**
     * Construye la URL JDBC de conexion a MySQL.
     *
     * @return URL en formato {@code jdbc:mysql://host:puerto/base}.
     */
    public String getDbUrl() {
        return "jdbc:mysql://" + getDbHost() + ":" + getDbPort() + "/" + getDbName();
    }
}
