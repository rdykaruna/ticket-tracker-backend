package com.karuna.ticket_tracker.dto;

import com.karuna.ticket_tracker.model.TicketPriority;
import com.karuna.ticket_tracker.model.TicketType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 120, message = "Title must be at most 120 characters")
        String title,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        @NotNull(message = "Type is required (BUG, TASK, FEATURE)")
        TicketType type,

        TicketPriority priority,

        @Size(max = 100, message = "Assignee must be at most 100 characters")
        String assignee
) {
}
