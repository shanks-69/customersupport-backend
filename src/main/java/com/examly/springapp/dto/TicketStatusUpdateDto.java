package com.examly.springapp.dto;

import jakarta.validation.constraints.NotNull;

public class TicketStatusUpdateDto {
    @NotNull
    private String status;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
