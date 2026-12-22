package com.karuna.ticket_tracker.dto;

import com.karuna.ticket_tracker.model.Ticket;
import com.karuna.ticket_tracker.model.TicketPriority;
import com.karuna.ticket_tracker.model.TicketStatus;
import com.karuna.ticket_tracker.model.TicketType;

import java.time.Instant;

public record TicketResponse(
        String id,
        String title,
        String description,
        TicketType type,
        TicketStatus status,
        TicketPriority priority,
        String assignee,
        Instant createdAt,
        Instant updatedAt
) {
    public static TicketResponse fromEntity(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getType(),
                ticket.getStatus(),
                ticket.getPriority(),
                ticket.getAssignee(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}
