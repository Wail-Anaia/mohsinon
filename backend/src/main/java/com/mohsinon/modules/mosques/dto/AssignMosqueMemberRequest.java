package com.mohsinon.modules.mosques.dto;

import com.mohsinon.core.security.authorization.model.MembershipRole;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public class AssignMosqueMemberRequest {

    @NotNull(message = "User ID is required")
    private UUID userId;

    @NotNull(message = "Membership role is required")
    private MembershipRole role;

    private Instant expiresAt;

    public AssignMosqueMemberRequest() {
    }

    public AssignMosqueMemberRequest(UUID userId, MembershipRole role) {
        this(userId, role, null);
    }

    public AssignMosqueMemberRequest(UUID userId, MembershipRole role, Instant expiresAt) {
        this.userId = userId;
        this.role = role;
        this.expiresAt = expiresAt;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public MembershipRole getRole() {
        return role;
    }

    public void setRole(MembershipRole role) {
        this.role = role;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}
