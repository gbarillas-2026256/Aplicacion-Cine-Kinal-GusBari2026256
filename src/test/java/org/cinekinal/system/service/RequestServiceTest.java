package org.cinekinal.system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.concurrent.atomic.AtomicBoolean;
import org.cinekinal.system.model.Action;
import org.cinekinal.system.model.AttemptResult;
import org.cinekinal.system.model.Employee;
import org.cinekinal.system.model.Request;
import org.cinekinal.system.repository.RequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RequestServiceTest {

    @Mock
    private RequestRepository requestRepo;

    private RequestService requestService;

    @BeforeEach
    void setUp() {
        requestService = new RequestService(new PermissionService(), requestRepo);
    }

    private Employee employeeWithLevel(int level) {
        Employee employee = new Employee();
        employee.setIdEmployee("emp-1");
        employee.setHierarchyLevel(level);
        return employee;
    }

    @Test
    @DisplayName("Sin sesion de empleado devuelve UNAUTHORIZED")
    void unauthorizedWhenNoEmployee() {
        AtomicBoolean executed = new AtomicBoolean(false);

        AttemptResult result = requestService.attempt(null, Action.VIEW_BILLBOARD, "motivo", () -> executed.set(true));

        assertEquals(AttemptResult.UNAUTHORIZED, result);
        assertFalse(executed.get());
        verifyNoInteractions(requestRepo);
    }

    @Test
    @DisplayName("Empleado sin visibilidad de la accion devuelve UNAUTHORIZED")
    void unauthorizedWhenActionNotVisible() {
        AttemptResult result = requestService.attempt(
                employeeWithLevel(4), Action.VIEW_EARNINGS, "motivo", () -> { });

        assertEquals(AttemptResult.UNAUTHORIZED, result);
        verifyNoInteractions(requestRepo);
    }

    @Test
    @DisplayName("Empleado con permiso directo ejecuta la accion sin crear solicitud")
    void executesDirectlyWhenAllowed() {
        AtomicBoolean executed = new AtomicBoolean(false);

        AttemptResult result = requestService.attempt(
                employeeWithLevel(4), Action.VIEW_BILLBOARD, "motivo", () -> executed.set(true));

        assertEquals(AttemptResult.EXECUTED, result);
        assertTrue(executed.get());
        verifyNoInteractions(requestRepo);
    }

    @Test
    @DisplayName("Empleado sin permiso directo crea una solicitud")
    void createsRequestWhenNotAllowedDirectly() {
        AttemptResult result = requestService.attempt(
                employeeWithLevel(3), Action.MANAGE_MOVIES, "Necesito agregar una pelicula", () -> { });

        assertEquals(AttemptResult.REQUESTED, result);
        verify(requestRepo).create("emp-1",
                Action.MANAGE_MOVIES.getDescription(), "Necesito agregar una pelicula");
    }

    @Test
    @DisplayName("Aprobar una solicitud registra la respuesta APROBADA")
    void approveRequest() {
        Request request = new Request();
        request.setIdRequest("req-1");

        requestService.approve(request, employeeWithLevel(1));

        verify(requestRepo).respond("req-1", "emp-1", "APROBADA", null);
    }

    @Test
    @DisplayName("Rechazar una solicitud registra la respuesta RECHAZADA con motivo")
    void rejectRequest() {
        Request request = new Request();
        request.setIdRequest("req-1");

        requestService.reject(request, employeeWithLevel(1), "Falta presupuesto");

        verify(requestRepo).respond("req-1", "emp-1", "RECHAZADA", "Falta presupuesto");
    }

    @Test
    @DisplayName("getPending delega en el repositorio")
    void getPendingDelegates() {
        requestService.getPending();
        verify(requestRepo).getPending();
    }

    @Test
    @DisplayName("getMyRequests consulta por el empleado de la sesion")
    void getMyRequestsDelegates() {
        Employee employee = employeeWithLevel(2);

        requestService.getMyRequests(employee);

        verify(requestRepo).getByEmployee("emp-1");
    }

    @Test
    @DisplayName("RequestRepository no se toca si el empleado es nulo")
    void noRepositoryCallsWithNullEmployee() {
        AttemptResult result = requestService.attempt(null, null, "motivo", () -> { });

        assertEquals(AttemptResult.UNAUTHORIZED, result);
        verifyNoInteractions(requestRepo);
    }

    @Test
    @DisplayName("No crea solicitud si la accion no existe")
    void noRequestWithNullAction() {
        AttemptResult result = requestService.attempt(employeeWithLevel(1), null, "motivo", () -> { });

        assertEquals(AttemptResult.UNAUTHORIZED, result);
        verifyNoInteractions(requestRepo);
    }

    @Test
    @DisplayName("El motivo vacio no impide registrar la solicitud")
    void requestWithEmptyReason() {
        requestService.attempt(employeeWithLevel(3), Action.MANAGE_MOVIES, "", () -> { });

        verify(requestRepo).create(anyString(), anyString(), anyString());
    }
}
