package com.mohsinon.modules.mosques.dto;

import com.mohsinon.core.security.authorization.entity.Membership;
import com.mohsinon.core.security.authorization.model.MembershipRole;
import com.mohsinon.core.security.authorization.model.MembershipStatus;
import com.mohsinon.modules.identity.domain.User;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO representing a localized mosque membership for governance and member listing.
 */
public class MosqueMemberResponse {

    private UUID id;
    private UUID userId;
    private String username;
    private String displayName;
    private String email;
    private MembershipRole role;
    private MembershipStatus status;
    private Instant expiresAt;
    private UUID assignedBy;
    private Instant createdAt;
    private Instant updatedAt;

    public MosqueMemberResponse() {
    }

    public MosqueMemberResponse(UUID id, UUID userId, String username, String displayName,
                                String email, MembershipRole role, MembershipStatus status,
                                Instant expiresAt, UUID assignedBy, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.role = role;
        this.status = status;
        this.expiresAt = expiresAt;
        this.assignedBy = assignedBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static MosqueMemberResponse from(Membership membership, User user) {
        if (membership == null) {
            return null;
        }

        String username = user != null ? user.getUsername() : null;
        String displayName = user != null ? user.getDisplayName() : null;
        String email = user != null ? user.getEmail() : null;

        return new MosqueMemberResponse(
                membership.getId(),
                membership.getUserId(),
                username,
                displayName,
                email,
                membership.getMembershipRole(),
                membership.getStatus(),
                membership.getExpiresAt(),
                membership.getAssignedBy(),
                membership.getCreatedAt(),
                membership.getUpdatedAt()
        );
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public MembershipRole getRole() {
        return role;
    }

    public void setRole(MembershipRole role) {
        this.role = role;
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public void setStatus(MembershipStatus status) {
        this.status = status;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public UUID getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(UUID assignedBy) {
        this.assignedBy = assignedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
