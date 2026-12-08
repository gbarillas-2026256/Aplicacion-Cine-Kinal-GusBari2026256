package org.cinekinal.system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import org.cinekinal.system.model.CashClosing;
import org.cinekinal.system.model.CashClosingDetail;
import org.cinekinal.system.model.CashClosingSaveStatus;
import org.cinekinal.system.repository.CashClosingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CashClosingServiceTest {

    @Mock
    private CashClosingRepository closingRepo;

    @InjectMocks
    private CashClosingService cashClosingService;

    private final Date today = Date.valueOf("2026-12-07");

    @Test
    @DisplayName("Resumen del dia delega en el repositorio")
    void dailySummaryDelegates() {
        CashClosingRepository.DailyTicketsSummary summary =
                new CashClosingRepository.DailyTicketsSummary(10, new BigDecimal("450.00"));
        when(closingRepo.getDailyTicketsSummary(today)).thenReturn(summary);

        assertSame(summary, cashClosingService.getDailyTicketsSummary(today));
    }

    @Test
    @DisplayName("Resumen del dia devuelve ceros si el repositorio falla")
    void dailySummaryReturnsZerosOnFailure() {
        when(closingRepo.getDailyTicketsSummary(any())).thenThrow(new RuntimeException("sin conexion"));

        CashClosingRepository.DailyTicketsSummary summary = cashClosingService.getDailyTicketsSummary(today);

        assertEquals(0, summary.getTicketsSold());
        assertEquals(BigDecimal.ZERO, summary.getTotalTickets());
    }

    @Test
    @DisplayName("Boletos por pelicula devuelve lista vacia si el repositorio falla")
    void ticketsPerMovieReturnsEmptyOnFailure() {
        when(closingRepo.getTicketsPerMovie(any())).thenThrow(new RuntimeException("sin conexion"));

        assertTrue(cashClosingService.getTicketsPerMovie(today).isEmpty());
    }

    @Test
    @DisplayName("Si ya existe corte del dia devuelve ALREADY_EXISTS_TODAY")
    void saveClosingAlreadyExists() {
        when(closingRepo.closingExistsToday("e1", today)).thenReturn(true);

        CashClosingSaveStatus status = cashClosingService.saveClosing(
                "e1", today, BigDecimal.TEN, 1, "nota", List.of());

        assertEquals(CashClosingSaveStatus.ALREADY_EXISTS_TODAY, status);
        verify(closingRepo, never()).create(anyString(), any(), any(), anyInt(), anyString());
    }

    @Test
    @DisplayName("Si el repositorio no crea el corte devuelve SAVE_ERROR")
    void saveClosingCreateReturnsNull() {
        when(closingRepo.closingExistsToday("e1", today)).thenReturn(false);
        when(closingRepo.create(eq("e1"), eq(today), any(), eq(1), anyString())).thenReturn(null);

        CashClosingSaveStatus status = cashClosingService.saveClosing(
                "e1", today, BigDecimal.TEN, 1, "nota", List.of());

        assertEquals(CashClosingSaveStatus.SAVE_ERROR, status);
    }

    @Test
    @DisplayName("Corte guardado correctamente devuelve SAVED y registra detalles")
    void saveClosingSuccess() {
        when(closingRepo.closingExistsToday("e1", today)).thenReturn(false);
        when(closingRepo.create(eq("e1"), eq(today), any(), eq(2), anyString())).thenReturn("corte-1");

        CashClosingDetail detail = new CashClosingDetail();
        detail.setCategory("DULCERIA");
        detail.setDescription("Palomitas");
        detail.setQuantity(2);
        detail.setUnitPrice(new BigDecimal("25.00"));

        CashClosingSaveStatus status = cashClosingService.saveClosing(
                "e1", today, new BigDecimal("90.00"), 2, "nota", List.of(detail));

        assertEquals(CashClosingSaveStatus.SAVED, status);
        verify(closingRepo).addDetail("corte-1", detail);
    }

    @Test
    @DisplayName("Excepcion al guardar devuelve SAVE_ERROR")
    void saveClosingException() {
        when(closingRepo.closingExistsToday("e1", today)).thenThrow(new RuntimeException("sin conexion"));

        CashClosingSaveStatus status = cashClosingService.saveClosing(
                "e1", today, BigDecimal.TEN, 1, "nota", List.of());

        assertEquals(CashClosingSaveStatus.SAVE_ERROR, status);
    }

    @Test
    @DisplayName("Consulta por rango de fechas devuelve lista vacia si falla")
    void getByDateRangeReturnsEmptyOnFailure() {
        when(closingRepo.getByDateRange(any(), any())).thenThrow(new RuntimeException("sin conexion"));

        assertTrue(cashClosingService.getByDateRange(today, today).isEmpty());
    }

    @Test
    @DisplayName("Detalle de corte devuelve lista vacia si falla")
    void getDetailsReturnsEmptyOnFailure() {
        when(closingRepo.getDetails(anyString())).thenThrow(new RuntimeException("sin conexion"));

        assertTrue(cashClosingService.getDetails("corte-1").isEmpty());
    }

    @Test
    @DisplayName("Consulta por rango delega en el repositorio")
    void getByDateRangeDelegates() {
        List<CashClosing> closings = List.of(new CashClosing());
        when(closingRepo.getByDateRange(today, today)).thenReturn(closings);

        assertSame(closings, cashClosingService.getByDateRange(today, today));
    }
}
