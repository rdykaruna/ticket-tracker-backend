package com.karuna.ticket_tracker.dto;

import com.karuna.ticket_tracker.model.TicketPriority;
import com.karuna.ticket_tracker.model.TicketStatus;
import com.karuna.ticket_tracker.model.TicketType;
import jakarta.validation.constraints.Size;

public record UpdateTicketRequest(
        @Size(min = 1, max = 120, message = "Title must be between 1 and 120 characters")
        String title,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        TicketType type,

        TicketStatus status,

        TicketPriority priority,

        @Size(max = 100, message = "Assignee must be at most 100 characters")
        String assignee
) {
}
