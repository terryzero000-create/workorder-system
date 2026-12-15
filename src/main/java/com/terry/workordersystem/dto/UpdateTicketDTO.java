package com.terry.workordersystem.dto;

import lombok.Data;

@Data
public class UpdateTicketDTO {
    private String title;
    private String description;
    private String priority;
    private String status;
}
