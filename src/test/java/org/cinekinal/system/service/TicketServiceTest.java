package org.cinekinal.system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import org.cinekinal.system.model.Ticket;
import org.cinekinal.system.model.TicketPurchaseStatus;
import org.cinekinal.system.repository.TicketRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepo;

    @InjectMocks
    private TicketService ticketService;

    @Test
    @DisplayName("Compra exitosa devuelve PURCHASE_COMPLETED")
    void purchaseCompleted() {
        TicketPurchaseStatus status = ticketService.purchase("f1", "c1", "a1", new BigDecimal("45.00"));

        assertEquals(TicketPurchaseStatus.PURCHASE_COMPLETED, status);
        verify(ticketRepo).purchase("f1", "c1", "a1", new BigDecimal("45.00"));
    }

    @Test
    @DisplayName("Asiento ya vendido devuelve SEAT_ALREADY_SOLD")
    void seatAlreadySold() {
        doThrow(new RuntimeException(new SQLIntegrityConstraintViolationException("Duplicate entry")))
                .when(ticketRepo).purchase(any(), any(), any(), any());

        TicketPurchaseStatus status = ticketService.purchase("f1", "c1", "a1", BigDecimal.TEN);

        assertEquals(TicketPurchaseStatus.SEAT_ALREADY_SOLD, status);
    }

    @Test
    @DisplayName("Error generico devuelve PURCHASE_ERROR")
    void purchaseError() {
        doThrow(new RuntimeException("fallo de red"))
                .when(ticketRepo).purchase(any(), any(), any(), any());

        TicketPurchaseStatus status = ticketService.purchase("f1", "c1", "a1", BigDecimal.TEN);

        assertEquals(TicketPurchaseStatus.PURCHASE_ERROR, status);
    }

    @Test
    @DisplayName("getTicketsByCustomer delega en el repositorio")
    void getTicketsByCustomerDelegates() {
        List<Ticket> tickets = List.of(new Ticket());
        when(ticketRepo.getTicketsByCustomer(eq("c1"))).thenReturn(tickets);

        assertSame(tickets, ticketService.getTicketsByCustomer("c1"));
    }
}
