package com.manideep.claims.claims.controller;

import com.manideep.claims.claims.dto.ClaimDetailResponse;
import com.manideep.claims.claims.dto.ClaimResponse;
import com.manideep.claims.claims.dto.ClaimSummary;
import com.manideep.claims.claims.dto.MessageRequest;
import com.manideep.claims.claims.dto.RejectRequest;
import com.manideep.claims.claims.dto.SettleRequest;
import com.manideep.claims.claims.service.ClaimQueryService;
import com.manideep.claims.claims.service.ClaimService;
import com.manideep.claims.shared.security.UserPrincipal;
import com.manideep.claims.shared.web.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Staff endpoints. GET: officers and managers. POST (actions): officers only (see SecurityConfig).
 */
@RestController
@RequestMapping("/api/staff/claims")
@RequiredArgsConstructor
public class StaffClaimController {

    private final ClaimService claimService;
    private final ClaimQueryService claimQueryService;

    // ---------- reads ----------

    // Unassigned claims of my team, oldest first. Managers pass ?teamId=motor-team
    @GetMapping("/queue")
    public PageResponse<ClaimSummary> queue(@RequestParam(required = false) String teamId,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size,
                                            @AuthenticationPrincipal UserPrincipal user) {
        return claimQueryService.teamQueue(user, teamId, page, size);
    }

    // My open workload
    @GetMapping("/mine")
    public PageResponse<ClaimSummary> mine(@RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int size,
                                           @AuthenticationPrincipal UserPrincipal user) {
        return claimQueryService.assignedTo(user.id(), page, size);
    }

    @GetMapping("/{claimId}")
    public ClaimDetailResponse detail(@PathVariable UUID claimId, @AuthenticationPrincipal UserPrincipal user) {
        return claimQueryService.staffClaimDetail(claimId, user);
    }

    // ---------- actions ----------

    @PostMapping("/{claimId}/assign")
    public ClaimResponse assign(@PathVariable UUID claimId, @AuthenticationPrincipal UserPrincipal user) {
        return claimService.assign(claimId, user);
    }

    @PostMapping("/{claimId}/request-info")
    public ClaimResponse requestInfo(@PathVariable UUID claimId,
                                     @Valid @RequestBody MessageRequest request,
                                     @AuthenticationPrincipal UserPrincipal user) {
        return claimService.requestInfo(claimId, user, request.message());
    }

    @PostMapping("/{claimId}/settle")
    public ClaimResponse settle(@PathVariable UUID claimId,
                                @Valid @RequestBody SettleRequest request,
                                @AuthenticationPrincipal UserPrincipal user) {
        return claimService.settle(claimId, user, request);
    }

    @PostMapping("/{claimId}/reject")
    public ClaimResponse reject(@PathVariable UUID claimId,
                                @Valid @RequestBody RejectRequest request,
                                @AuthenticationPrincipal UserPrincipal user) {
        return claimService.reject(claimId, user, request.reason());
    }
}
