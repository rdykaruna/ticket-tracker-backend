package com.karuna.ticket_tracker.service;

import com.karuna.ticket_tracker.dto.CreateTicketRequest;
import com.karuna.ticket_tracker.dto.TicketResponse;
import com.karuna.ticket_tracker.dto.UpdateTicketRequest;
import com.karuna.ticket_tracker.exception.ResourceNotFoundException;
import com.karuna.ticket_tracker.model.Ticket;
import com.karuna.ticket_tracker.model.TicketPriority;
import com.karuna.ticket_tracker.model.TicketStatus;
import com.karuna.ticket_tracker.model.TicketType;
import com.karuna.ticket_tracker.repository.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private TicketService ticketService;

    @Test
    void createTicket_setsDefaultsAndTrimsTitle() {
        CreateTicketRequest request = new CreateTicketRequest(
                "  Fix login bug  ",
                "Crash on empty password",
                TicketType.BUG,
                null,
                "Karuna"
        );

        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket t = invocation.getArgument(0);
            t.setId("6b2415562e5e3d64279e0585");
            return t;
        });

        TicketResponse response = ticketService.createTicket(request);

        assertEquals("6b2415562e5e3d64279e0585", response.id());
        assertEquals("Fix login bug", response.title());
        assertEquals(TicketStatus.OPEN, response.status());
        assertEquals(TicketPriority.MEDIUM, response.priority());
        assertNotNull(response.createdAt());
        assertNotNull(response.updatedAt());
        verify(ticketRepository, times(1)).save(any(Ticket.class));
    }

    @Test
    void getAllTickets_usesStatusAndTypeFilterWhenBothProvided() {
        when(ticketRepository.findByStatusAndType(TicketStatus.OPEN, TicketType.BUG))
                .thenReturn(List.of());

        List<TicketResponse> result = ticketService.getAllTickets(TicketStatus.OPEN, TicketType.BUG);

        assertTrue(result.isEmpty());
        verify(ticketRepository).findByStatusAndType(TicketStatus.OPEN, TicketType.BUG);
        verify(ticketRepository, never()).findAll();
    }

    @Test
    void getTicketById_throwsWhenMissing() {
        when(ticketRepository.findById("missing-id")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> ticketService.getTicketById("missing-id"));
    }

    @Test
    void updateTicket_partiallyUpdatesFields() {
        Instant initial = Instant.parse("2026-12-17T10:00:00Z");
        Ticket existing = new Ticket();
        existing.setId("id-1");
        existing.setTitle("Old title");
        existing.setDescription("Old desc");
        existing.setType(TicketType.BUG);
        existing.setStatus(TicketStatus.OPEN);
        existing.setPriority(TicketPriority.LOW);
        existing.setAssignee("Karuna");
        existing.setCreatedAt(initial);
        existing.setUpdatedAt(initial);

        when(ticketRepository.findById("id-1")).thenReturn(Optional.of(existing));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateTicketRequest update = new UpdateTicketRequest(
                null,
                null,
                null,
                TicketStatus.IN_PROGRESS,
                TicketPriority.HIGH,
                null
        );

        TicketResponse updated = ticketService.updateTicket("id-1", update);

        assertEquals("Old title", updated.title());
        assertEquals(TicketStatus.IN_PROGRESS, updated.status());
        assertEquals(TicketPriority.HIGH, updated.priority());
        assertEquals(initial, updated.createdAt());
        assertTrue(updated.updatedAt().isAfter(initial) || updated.updatedAt().equals(initial));
    }

    @Test
    void deleteTicket_deletesWhenFound() {
        Ticket existing = new Ticket();
        existing.setId("id-1");
        when(ticketRepository.findById("id-1")).thenReturn(Optional.of(existing));

        ticketService.deleteTicket("id-1");

        verify(ticketRepository).delete(existing);
    }
}
