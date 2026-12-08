package org.cinekinal.system.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TicketModelTest {

    @Test
    @DisplayName("El asiento se formatea como fila + numero")
    void formatsSeatLabel() {
        Ticket ticket = new Ticket();
        ticket.setRow("A");
        ticket.setNumber(5);

        assertEquals("A5", ticket.getFormattedSeat());
    }

    @Test
    @DisplayName("La fila nula no rompe el formato del asiento")
    void formatsSeatWithoutRow() {
        Ticket ticket = new Ticket();
        ticket.setNumber(12);

        assertEquals("12", ticket.getFormattedSeat());
    }

    @Test
    @DisplayName("Los alias de fecha y hora funcionan")
    void dateAndTimeAliases() {
        Ticket ticket = new Ticket();
        Date date = Date.valueOf("2026-12-07");
        Time time = Time.valueOf("18:30:00");

        ticket.setDate(date);
        ticket.setTime(time);

        assertEquals(date, ticket.getShowDate());
        assertEquals(time, ticket.getShowTime());
    }

    @Test
    @DisplayName("El estado de entrada usado se refleja en isUsed")
    void usedAlias() {
        Ticket ticket = new Ticket();
        assertFalse(ticket.isUsed());

        ticket.setUsed(true);

        assertTrue(ticket.isUsed());
        assertTrue(ticket.isEntryUsed());
    }

    @Test
    @DisplayName("Los precios usan BigDecimal")
    void storesFinalPrice() {
        Ticket ticket = new Ticket();
        ticket.setFinalPrice(new BigDecimal("45.50"));

        assertEquals(new BigDecimal("45.50"), ticket.getFinalPrice());
    }
}
