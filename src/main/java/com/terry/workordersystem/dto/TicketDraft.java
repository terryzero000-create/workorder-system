package com.terry.workordersystem.dto;

import java.util.UUID;

public record TicketDraft(UUID id, String title, String description, String state, Long ticketId) {}
