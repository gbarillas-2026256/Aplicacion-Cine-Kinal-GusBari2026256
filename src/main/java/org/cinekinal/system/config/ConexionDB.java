package org.cinekinal.system.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexion singleton a MySQL.
 *
 * <p>Los parametros de conexion se obtienen de {@link AppConfig}, que lee
 * {@code application.properties} y las variables de entorno. La conexion se
 * reabre automaticamente si se detecta cerrada o invalida.</p>
 */
public class ConexionDB {

    private static ConexionDB instanciaConexionDB;
    private Connection connection;

    private ConexionDB() {
        conectar();
    }

    private void conectar() {
        AppConfig config = AppConfig.getInstance();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(
                    config.getDbUrl(),
                    config.getDbUser(),
                    config.getDbPassword());
        } catch (ClassNotFoundException classNotFound) {
            throw new RuntimeException(
                "No se encontro el driver de MySQL (mysql-connector-j). "
                + "Revisa que la dependencia este declarada en el pom.xml.", classNotFound);
        } catch (SQLException sqlException) {
            throw new RuntimeException(
                "No se pudo conectar a la base de datos '" + config.getDbName()
                + "' en " + config.getDbHost() + ":" + config.getDbPort()
                + " con el usuario '" + config.getDbUser() + "'. "
                + "Verifica que MySQL este corriendo y que hayas ejecutado "
                + "database/cine_db_completo.sql completo. "
                + "Detalle: " + sqlException.getMessage(), sqlException);
        }
    }

    public static synchronized ConexionDB getInstanciaConexionDB() {
        if (instanciaConexionDB == null) {
            instanciaConexionDB = new ConexionDB();
        }
        return instanciaConexionDB;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(2)) {
                conectar();
            }
        } catch (SQLException e) {
            conectar();
        }
        return connection;
    }

    /**
     * Abre una conexion independiente para tareas en segundo plano.
     * La conexion compartida del singleton no es segura para uso concurrente.
     */
    public Connection openConnection() throws SQLException {
        AppConfig config = AppConfig.getInstance();
        return DriverManager.getConnection(
                config.getDbUrl(),
                config.getDbUser(),
                config.getDbPassword());
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }
}
