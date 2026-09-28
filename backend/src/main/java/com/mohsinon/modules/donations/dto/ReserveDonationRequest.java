package com.mohsinon.modules.donations.dto;

import jakarta.validation.constraints.Size;

public class ReserveDonationRequest {

    @Size(max = 255, message = "Reservation note must not exceed 255 characters")
    private String note;

    public ReserveDonationRequest() {
    }

    public ReserveDonationRequest(String note) {
        this.note = note;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
