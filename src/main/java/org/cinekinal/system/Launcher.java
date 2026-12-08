package org.cinekinal.system;

/**
 * Punto de entrada alternativo para el JAR ejecutable y el empaquetado con jpackage.
 *
 * <p>La JVM bloquea el arranque directo de una clase que extiende
 * {@link javafx.application.Application} cuando JavaFX se carga desde el
 * classpath (fat JAR). Delegar en esta clase que no extiende Application
 * evita la validacion del launcher y permite que JavaFX inicialice desde el JAR.</p>
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        ClasePrincipal.main(args);
    }
}
