package org.cinekinal.system.utils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.cinekinal.system.model.Customer;
import org.cinekinal.system.model.Employee;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SessionTest {

    @AfterEach
    void tearDown() {
        Session.logout();
    }

    @Test
    @DisplayName("Sin login no hay sesion activa")
    void startsWithoutSession() {
        assertFalse(Session.isEmployee());
        assertFalse(Session.isCustomer());
        assertNull(Session.getCurrentEmployee());
        assertNull(Session.getCurrentCustomer());
    }

    @Test
    @DisplayName("Login como empleado activa la sesion de empleado")
    void loginAsEmployee() {
        Employee employee = new Employee();
        employee.setUsername("admin");

        Session.loginAsEmployee(employee);

        assertTrue(Session.isEmployee());
        assertFalse(Session.isCustomer());
        assertSame(employee, Session.getCurrentEmployee());
    }

    @Test
    @DisplayName("Login como cliente activa la sesion de cliente")
    void loginAsCustomer() {
        Customer customer = new Customer();
        customer.setUsername("cliente");

        Session.loginAsCustomer(customer);

        assertTrue(Session.isCustomer());
        assertFalse(Session.isEmployee());
        assertSame(customer, Session.getCurrentCustomer());
    }

    @Test
    @DisplayName("El login de cliente limpia la sesion de empleado y viceversa")
    void switchingSessionTypeClearsPreviousUser() {
        Session.loginAsEmployee(new Employee());
        Session.loginAsCustomer(new Customer());
        assertNull(Session.getCurrentEmployee());

        Session.loginAsEmployee(new Employee());
        assertNull(Session.getCurrentCustomer());
    }

    @Test
    @DisplayName("Logout limpia ambos tipos de sesion")
    void logoutClearsBothSessions() {
        Session.loginAsEmployee(new Employee());
        Session.loginAsCustomer(new Customer());

        Session.logout();

        assertFalse(Session.isEmployee());
        assertFalse(Session.isCustomer());
        assertNull(Session.getCurrentEmployee());
        assertNull(Session.getCurrentCustomer());
    }
}
