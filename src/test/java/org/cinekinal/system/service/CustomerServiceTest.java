package org.cinekinal.system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.SQLIntegrityConstraintViolationException;
import org.cinekinal.system.model.Customer;
import org.cinekinal.system.model.CustomerRegistrationStatus;
import org.cinekinal.system.repository.CustomerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepo;

    @InjectMocks
    private CustomerService customerService;

    @Test
    @DisplayName("Login exitoso devuelve el cliente")
    void loginSuccess() {
        Customer customer = new Customer();
        customer.setUsername("cliente");
        when(customerRepo.login("cliente", "clave")).thenReturn(customer);

        assertSame(customer, customerService.login("cliente", "clave"));
    }

    @Test
    @DisplayName("Error de BD en login devuelve null")
    void loginFailureReturnsNull() {
        when(customerRepo.login(anyString(), anyString())).thenThrow(new RuntimeException("sin conexion"));

        assertNull(customerService.login("cliente", "clave"));
    }

    @Test
    @DisplayName("Registro exitoso devuelve CUSTOMER_CREATED")
    void registerSuccess() {
        CustomerRegistrationStatus status = customerService.register(
                "Luis", "Perez", "luis@correo.com", "luis", "clave123");

        assertEquals(CustomerRegistrationStatus.CUSTOMER_CREATED, status);
        verify(customerRepo).create(any(Customer.class));
    }

    @Test
    @DisplayName("Usuario duplicado devuelve USERNAME_ALREADY_REGISTERED")
    void registerDuplicateUsername() {
        doThrow(new RuntimeException(new SQLIntegrityConstraintViolationException(
                "Duplicate entry 'luis' for key 'uq_clientes_usuario'")))
                .when(customerRepo).create(any(Customer.class));

        CustomerRegistrationStatus status = customerService.register(
                "Luis", "Perez", "luis@correo.com", "luis", "clave123");

        assertEquals(CustomerRegistrationStatus.USERNAME_ALREADY_REGISTERED, status);
    }

    @Test
    @DisplayName("Correo duplicado devuelve EMAIL_ALREADY_REGISTERED")
    void registerDuplicateEmail() {
        doThrow(new RuntimeException(new SQLIntegrityConstraintViolationException(
                "Duplicate entry 'luis@correo.com' for key 'uq_clientes_correo'")))
                .when(customerRepo).create(any(Customer.class));

        CustomerRegistrationStatus status = customerService.register(
                "Luis", "Perez", "luis@correo.com", "luis", "clave123");

        assertEquals(CustomerRegistrationStatus.EMAIL_ALREADY_REGISTERED, status);
    }

    @Test
    @DisplayName("Error generico en registro devuelve CREATION_ERROR")
    void registerGenericError() {
        doThrow(new RuntimeException("fallo inesperado"))
                .when(customerRepo).create(any(Customer.class));

        CustomerRegistrationStatus status = customerService.register(
                "Luis", "Perez", "luis@correo.com", "luis", "clave123");

        assertEquals(CustomerRegistrationStatus.CREATION_ERROR, status);
    }
}
