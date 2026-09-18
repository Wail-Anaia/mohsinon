package com.mohsinon.modules.mosques.web;

import com.mohsinon.core.exception.ResourceNotFoundException;
import com.mohsinon.core.security.CurrentUserProvider;
import com.mohsinon.core.security.authorization.entity.Membership;
import com.mohsinon.core.security.authorization.model.ResourceContext;
import com.mohsinon.core.security.authorization.repository.MembershipRepository;
import com.mohsinon.core.security.authorization.service.MembershipService;
import com.mohsinon.modules.identity.domain.User;
import com.mohsinon.modules.identity.repository.UserRepository;
import com.mohsinon.modules.mosques.dto.AssignMosqueMemberRequest;
import com.mohsinon.modules.mosques.dto.MosqueMemberResponse;
import com.mohsinon.modules.mosques.repository.MosqueRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/mosques/{mosqueId}/members")
@Tag(name = "Mosque Governance & Memberships", description = "Endpoints for managing local mosque governance, appointments, and membership roles")
public class MosqueMembershipController {

    private final MembershipService membershipService;
    private final MembershipRepository membershipRepository;
    private final MosqueRepository mosqueRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    public MosqueMembershipController(MembershipService membershipService,
                                      MembershipRepository membershipRepository,
                                      MosqueRepository mosqueRepository,
                                      UserRepository userRepository,
                                      CurrentUserProvider currentUserProvider) {
        this.membershipService = membershipService;
        this.membershipRepository = membershipRepository;
        this.mosqueRepository = mosqueRepository;
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    @PreAuthorize("@authz.hasPermission(principal, 'MOSQUE_MANAGE_MEMBERS', 'MOSQUE', #mosqueId)")
    @Operation(
            summary = "List mosque members",
            description = "Retrieves all active local governance members and appointed leadership roles for a specific mosque.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<List<MosqueMemberResponse>> listMembers(@PathVariable("mosqueId") UUID mosqueId) {
        verifyMosqueExists(mosqueId);

        List<Membership> memberships = membershipService.getResourceActiveMemberships(ResourceContext.TYPE_MOSQUE, mosqueId);

        List<MosqueMemberResponse> responses = memberships.stream()
                .map(m -> {
                    User user = userRepository.findById(m.getUserId()).orElse(null);
                    return MosqueMemberResponse.from(m, user);
                })
                .toList();

        return ResponseEntity.ok(responses);
    }

    @PostMapping
    @PreAuthorize("@authz.hasPermission(principal, 'MOSQUE_MANAGE_MEMBERS', 'MOSQUE', #mosqueId)")
    @Operation(
            summary = "Assign a local membership role",
            description = "Assigns a localized leadership or committee role to a user within the specified mosque.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<MosqueMemberResponse> assignMember(@PathVariable("mosqueId") UUID mosqueId,
                                                             @Valid @RequestBody AssignMosqueMemberRequest request) {
        verifyMosqueExists(mosqueId);
        UUID currentUserId = currentUserProvider.requireCurrentUserId();

        Membership membership = membershipService.assignMembership(
                request.getUserId(),
                ResourceContext.mosque(mosqueId),
                request.getRole(),
                request.getExpiresAt(),
                currentUserId
        );

        User user = userRepository.findById(request.getUserId()).orElse(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(MosqueMemberResponse.from(membership, user));
    }

    @DeleteMapping("/{membershipId}")
    @PreAuthorize("@authz.hasPermission(principal, 'MOSQUE_MANAGE_MEMBERS', 'MOSQUE', #mosqueId)")
    @Operation(
            summary = "Revoke mosque membership",
            description = "Revokes a local membership role within a mosque. Strictly guarantees cross-mosque resource isolation.",
            security = @SecurityRequirement(name = "BearerAuth")
    )
    public ResponseEntity<Map<String, String>> revokeMember(@PathVariable("mosqueId") UUID mosqueId,
                                                            @PathVariable("membershipId") UUID membershipId) {
        verifyMosqueExists(mosqueId);

        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new ResourceNotFoundException("Membership", membershipId));

        if (!ResourceContext.TYPE_MOSQUE.equalsIgnoreCase(membership.getResourceType()) ||
                !mosqueId.equals(membership.getResourceId())) {
            throw new ResourceNotFoundException("Membership", membershipId);
        }

        membershipService.revokeMembership(membershipId);
        return ResponseEntity.ok(Map.of("message", "Membership revoked successfully."));
    }

    private void verifyMosqueExists(UUID mosqueId) {
        if (!mosqueRepository.existsById(mosqueId)) {
            throw new ResourceNotFoundException("Mosque", mosqueId);
        }
    }
}
