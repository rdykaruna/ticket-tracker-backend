package com.karuna.ticket_tracker.controller;

import com.karuna.ticket_tracker.dto.TicketResponse;
import com.karuna.ticket_tracker.exception.GlobalExceptionHandler;
import com.karuna.ticket_tracker.exception.ResourceNotFoundException;
import com.karuna.ticket_tracker.model.TicketPriority;
import com.karuna.ticket_tracker.model.TicketStatus;
import com.karuna.ticket_tracker.model.TicketType;
import com.karuna.ticket_tracker.service.TicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TicketController.class)
@Import(GlobalExceptionHandler.class)
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TicketService ticketService;

    private TicketResponse sampleResponse() {
        Instant now = Instant.parse("2026-12-20T10:00:00Z");
        return new TicketResponse(
                "6b2415562e5e3d64279e0585",
                "Fix login crash",
                "App closes on empty password",
                TicketType.BUG,
                TicketStatus.OPEN,
                TicketPriority.HIGH,
                "Karuna",
                now,
                now
        );
    }

    @Test
    void createTicket_returns201() throws Exception {
        when(ticketService.createTicket(any())).thenReturn(sampleResponse());

        String payload = """
                {
                  "title": "Fix login crash",
                  "description": "App closes on empty password",
                  "type": "BUG",
                  "priority": "HIGH",
                  "assignee": "Karuna"
                }
                """;

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("6b2415562e5e3d64279e0585"))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void createTicket_blankTitle_returns400() throws Exception {
        String payload = """
                {
                  "title": "   ",
                  "type": "BUG"
                }
                """;

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    void getAllTickets_returns200() throws Exception {
        when(ticketService.getAllTickets(null, null)).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Fix login crash"));
    }

    @Test
    void getTicketById_notFound_returns404() throws Exception {
        when(ticketService.getTicketById("missing"))
                .thenThrow(new ResourceNotFoundException("Ticket not found with id: missing"));

        mockMvc.perform(get("/api/tickets/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void updateTicket_returns200() throws Exception {
        when(ticketService.updateTicket(eq("6b2415562e5e3d64279e0585"), any()))
                .thenReturn(sampleResponse());

        mockMvc.perform(patch("/api/tickets/6b2415562e5e3d64279e0585")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteTicket_returns204() throws Exception {
        mockMvc.perform(delete("/api/tickets/6b2415562e5e3d64279e0585"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteTicket_missing_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Ticket not found with id: missing"))
                .when(ticketService).deleteTicket("missing");

        mockMvc.perform(delete("/api/tickets/missing"))
                .andExpect(status().isNotFound());
    }
}
