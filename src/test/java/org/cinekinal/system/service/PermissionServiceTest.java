package org.cinekinal.system.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.cinekinal.system.model.Action;
import org.cinekinal.system.model.Employee;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PermissionServiceTest {

    private final PermissionService service = new PermissionService();

    private Employee employeeWithLevel(int level) {
        Employee employee = new Employee();
        employee.setHierarchyLevel(level);
        return employee;
    }

    @Test
    @DisplayName("Empleado o accion nulos no tienen permisos")
    void nullInputsHaveNoPermission() {
        assertFalse(service.canView(null, Action.VIEW_BILLBOARD));
        assertFalse(service.canView(employeeWithLevel(1), null));
        assertFalse(service.canExecuteDirectly(null, Action.VIEW_BILLBOARD));
        assertFalse(service.canExecuteDirectly(employeeWithLevel(1), null));
        assertFalse(service.needsRequest(null, Action.VIEW_BILLBOARD));
        assertFalse(service.needsRequest(employeeWithLevel(1), null));
    }

    @Test
    @DisplayName("Owner (nivel 1) puede ver y ejecutar todo")
    void ownerCanDoEverything() {
        Employee owner = employeeWithLevel(1);
        assertTrue(service.canView(owner, Action.VIEW_EARNINGS));
        assertTrue(service.canExecuteDirectly(owner, Action.VIEW_EARNINGS));
        assertTrue(service.canExecuteDirectly(owner, Action.MANAGE_MOVIES));
        assertTrue(service.canExecuteDirectly(owner, Action.CHANGE_PRICE));
        assertFalse(service.needsRequest(owner, Action.CHANGE_PRICE));
    }

    @Test
    @DisplayName("Manager (nivel 2) ve precios pero necesita solicitud para cambiarlos")
    void managerNeedsRequestForPriceChange() {
        Employee manager = employeeWithLevel(2);
        assertTrue(service.canView(manager, Action.CHANGE_PRICE));
        assertFalse(service.canExecuteDirectly(manager, Action.CHANGE_PRICE));
        assertTrue(service.needsRequest(manager, Action.CHANGE_PRICE));
    }

    @Test
    @DisplayName("Supervisor (nivel 3) no ve ganancias pero si reportes")
    void supervisorSeesReportsButNotEarnings() {
        Employee supervisor = employeeWithLevel(3);
        assertFalse(service.canView(supervisor, Action.VIEW_EARNINGS));
        assertTrue(service.canView(supervisor, Action.VIEW_REPORTS));
        assertTrue(service.canExecuteDirectly(supervisor, Action.VIEW_REPORTS));
    }

    @Test
    @DisplayName("Empleado (nivel 4) solo accede a acciones operativas")
    void employeeOnlySeesOperationalActions() {
        Employee employee = employeeWithLevel(4);
        assertFalse(service.canView(employee, Action.VIEW_REPORTS));
        assertTrue(service.canView(employee, Action.VIEW_BILLBOARD));
        assertTrue(service.canExecuteDirectly(employee, Action.VIEW_BILLBOARD));
        assertTrue(service.canExecuteDirectly(employee, Action.CASH_CLOSING));
    }

    @Test
    @DisplayName("Necesita solicitud cuando puede ver pero no ejecutar")
    void needsRequestWhenVisibleButNotExecutable() {
        Employee supervisor = employeeWithLevel(3);
        assertTrue(service.canView(supervisor, Action.MANAGE_MOVIES));
        assertFalse(service.canExecuteDirectly(supervisor, Action.MANAGE_MOVIES));
        assertTrue(service.needsRequest(supervisor, Action.MANAGE_MOVIES));
    }
}
