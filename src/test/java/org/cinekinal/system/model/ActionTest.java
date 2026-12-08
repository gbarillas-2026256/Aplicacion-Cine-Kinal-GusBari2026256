package org.cinekinal.system.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ActionTest {

    @Test
    @DisplayName("Todas las acciones tienen descripcion y niveles validos")
    void allActionsAreWellDefined() {
        for (Action action : Action.values()) {
            assertFalse(action.getDescription().isBlank(), "Descripcion vacia en " + action);
            assertTrue(action.getVisibleLevel() >= 1 && action.getVisibleLevel() <= 4,
                    "Nivel visible fuera de rango en " + action);
            assertTrue(action.getFreeLevel() >= 1 && action.getFreeLevel() <= 4,
                    "Nivel libre fuera de rango en " + action);
        }
    }

    @Test
    @DisplayName("Ver ganancias requiere nivel manager")
    void viewEarningsRequiresManager() {
        assertEquals(2, Action.VIEW_EARNINGS.getVisibleLevel());
        assertEquals(2, Action.VIEW_EARNINGS.getFreeLevel());
    }

    @Test
    @DisplayName("Administrar peliculas es visible para supervisor pero libre solo para owner")
    void manageMoviesLevels() {
        assertEquals(3, Action.MANAGE_MOVIES.getVisibleLevel());
        assertEquals(1, Action.MANAGE_MOVIES.getFreeLevel());
    }

    @Test
    @DisplayName("Acciones operativas estan disponibles para empleados")
    void operationalActionsAvailableToEmployees() {
        assertEquals(4, Action.VIEW_BILLBOARD.getFreeLevel());
        assertEquals(4, Action.VERIFY_ENTRY.getFreeLevel());
        assertEquals(4, Action.BOX_OFFICE_SALE.getFreeLevel());
        assertEquals(4, Action.CASH_CLOSING.getFreeLevel());
    }
}
