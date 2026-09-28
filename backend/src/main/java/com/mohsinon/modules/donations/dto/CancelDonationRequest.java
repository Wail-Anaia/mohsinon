package com.mohsinon.modules.donations.dto;

import jakarta.validation.constraints.Size;

public class CancelDonationRequest {

    @Size(max = 255, message = "Cancellation reason must not exceed 255 characters")
    private String reason;

    public CancelDonationRequest() {
    }

    public CancelDonationRequest(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
