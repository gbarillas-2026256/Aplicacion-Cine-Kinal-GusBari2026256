package org.cinekinal.system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import org.cinekinal.system.model.Employee;
import org.cinekinal.system.model.EmployeeRegistrationStatus;
import org.cinekinal.system.repository.EmployeeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepo;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    @DisplayName("Login exitoso devuelve el empleado")
    void loginSuccess() {
        Employee employee = new Employee();
        employee.setUsername("admin");
        when(employeeRepo.login("admin", "clave")).thenReturn(employee);

        assertSame(employee, employeeService.login("admin", "clave"));
    }

    @Test
    @DisplayName("Error de BD en login devuelve null")
    void loginFailureReturnsNull() {
        when(employeeRepo.login(anyString(), anyString())).thenThrow(new RuntimeException("sin conexion"));

        assertNull(employeeService.login("admin", "clave"));
    }

    @Test
    @DisplayName("Registro exitoso devuelve EMPLOYEE_CREATED")
    void registerSuccess() {
        EmployeeRegistrationStatus status = employeeService.register(
                "Ana", "Lopez", "ana@cinekinal.org", "ana", "clave123", 4);

        assertEquals(EmployeeRegistrationStatus.EMPLOYEE_CREATED, status);
        verify(employeeRepo).create(any(Employee.class));
    }

    @Test
    @DisplayName("Usuario duplicado devuelve USERNAME_ALREADY_EXISTS")
    void registerDuplicateUsername() {
        doThrow(new RuntimeException(new SQLIntegrityConstraintViolationException(
                "Duplicate entry 'ana' for key 'uq_empleados_usuario'")))
                .when(employeeRepo).create(any(Employee.class));

        EmployeeRegistrationStatus status = employeeService.register(
                "Ana", "Lopez", "ana@cinekinal.org", "ana", "clave123", 4);

        assertEquals(EmployeeRegistrationStatus.USERNAME_ALREADY_EXISTS, status);
    }

    @Test
    @DisplayName("Correo duplicado devuelve EMAIL_ALREADY_EXISTS")
    void registerDuplicateEmail() {
        doThrow(new RuntimeException(new SQLIntegrityConstraintViolationException(
                "Duplicate entry 'ana@cinekinal.org' for key 'uq_empleados_correo'")))
                .when(employeeRepo).create(any(Employee.class));

        EmployeeRegistrationStatus status = employeeService.register(
                "Ana", "Lopez", "ana@cinekinal.org", "ana", "clave123", 4);

        assertEquals(EmployeeRegistrationStatus.EMAIL_ALREADY_EXISTS, status);
    }

    @Test
    @DisplayName("Otra violacion de integridad devuelve CREATION_ERROR")
    void registerOtherIntegrityError() {
        doThrow(new RuntimeException(new SQLIntegrityConstraintViolationException("otra llave")))
                .when(employeeRepo).create(any(Employee.class));

        EmployeeRegistrationStatus status = employeeService.register(
                "Ana", "Lopez", "ana@cinekinal.org", "ana", "clave123", 4);

        assertEquals(EmployeeRegistrationStatus.CREATION_ERROR, status);
    }

    @Test
    @DisplayName("Error generico en registro devuelve CREATION_ERROR")
    void registerGenericError() {
        doThrow(new RuntimeException("fallo inesperado"))
                .when(employeeRepo).create(any(Employee.class));

        EmployeeRegistrationStatus status = employeeService.register(
                "Ana", "Lopez", "ana@cinekinal.org", "ana", "clave123", 4);

        assertEquals(EmployeeRegistrationStatus.CREATION_ERROR, status);
    }

    @Test
    @DisplayName("getAll devuelve lista vacia si el repositorio falla")
    void getAllReturnsEmptyOnFailure() {
        when(employeeRepo.getAll()).thenThrow(new RuntimeException("sin conexion"));

        assertTrue(employeeService.getAll().isEmpty());
    }

    @Test
    @DisplayName("Baja de empleado exitosa devuelve true")
    void deactivateSuccess() {
        assertTrue(employeeService.deactivate("e1", "Renuncia"));
        verify(employeeRepo).deactivate("e1", "Renuncia");
    }

    @Test
    @DisplayName("Baja de empleado fallida devuelve false")
    void deactivateFailure() {
        doThrow(new RuntimeException("sin conexion"))
                .when(employeeRepo).deactivate(anyString(), anyString());

        assertFalse(employeeService.deactivate("e1", "Renuncia"));
    }

    @Test
    @DisplayName("Edicion exitosa devuelve true")
    void editSuccess() {
        assertTrue(employeeService.edit("e1", "Ana", "Lopez", "ana@cinekinal.org", 3));
    }

    @Test
    @DisplayName("Edicion fallida devuelve false")
    void editFailure() {
        doThrow(new RuntimeException("sin conexion"))
                .when(employeeRepo).edit(anyString(), anyString(), anyString(), anyString(), any(Integer.class));

        assertFalse(employeeService.edit("e1", "Ana", "Lopez", "ana@cinekinal.org", 3));
    }

    @Test
    @DisplayName("Reporte exitoso devuelve true")
    void reportSuccess() {
        assertTrue(employeeService.report("e1", "r1", "RETARDO", "Llego tarde"));
    }

    @Test
    @DisplayName("Reporte fallido devuelve false")
    void reportFailure() {
        doThrow(new RuntimeException("sin conexion"))
                .when(employeeRepo).report(anyString(), anyString(), anyString(), anyString());

        assertFalse(employeeService.report("e1", "r1", "RETARDO", "Llego tarde"));
    }

    @Test
    @DisplayName("getAll delega en el repositorio")
    void getAllDelegates() {
        List<Employee> employees = List.of(new Employee());
        when(employeeRepo.getAll()).thenReturn(employees);

        assertSame(employees, employeeService.getAll());
    }
}
