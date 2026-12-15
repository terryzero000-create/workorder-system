package com.terry.workordersystem.dto;

import java.util.List;

public record TicketPage(long total, int page, int size, List<Item> items) {
    public record Item(Long id, String title, String status, String priority) {}
}
