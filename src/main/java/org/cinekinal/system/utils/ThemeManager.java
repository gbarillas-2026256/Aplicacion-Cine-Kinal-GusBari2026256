package org.cinekinal.system.utils;

import javafx.scene.Parent;

/**
 * Preferencia visual global de la aplicacion.
 *
 * El tema oscuro es el predeterminado. El boton flotante del panel
 * principal alterna a tema claro agregando la clase CSS "light-theme"
 * a la raiz de la escena; SceneManager la vuelve a aplicar en cada
 * cambio de vista para conservar la preferencia durante la sesion.
 */
public final class ThemeManager {

    private static final String LIGHT_THEME_CLASS = "light-theme";
    private static boolean lightMode = false;

    private ThemeManager() {
    }

    public static boolean isLightMode() {
        return lightMode;
    }

    public static void toggle() {
        lightMode = !lightMode;
    }

    public static void apply(Parent root) {
        if (root == null) {
            return;
        }
        if (lightMode) {
            if (!root.getStyleClass().contains(LIGHT_THEME_CLASS)) {
                root.getStyleClass().add(LIGHT_THEME_CLASS);
            }
        } else {
            root.getStyleClass().remove(LIGHT_THEME_CLASS);
        }
    }
}
