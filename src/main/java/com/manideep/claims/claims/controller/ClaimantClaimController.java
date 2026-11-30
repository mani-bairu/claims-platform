package com.manideep.claims.claims.controller;

import com.manideep.claims.claims.dto.*;
import com.manideep.claims.claims.service.ClaimQueryService;
import com.manideep.claims.claims.service.ClaimService;
import com.manideep.claims.shared.security.UserPrincipal;
import com.manideep.claims.shared.web.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/claimant/claims")    // CLAIMANT only (SecurityConfig)
@RequiredArgsConstructor
public class ClaimantClaimController {

    private final ClaimService claimService;
    private final ClaimQueryService claimQueryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse submit(@RequestHeader("Idempotency-Key") String idempotencyKey,   // missing → 400
                                @Valid @RequestBody SubmitClaimRequest request,
                                @AuthenticationPrincipal UserPrincipal user) {             // from the JWT
        return claimService.submit(request, user.id(), idempotencyKey);
    }

    @GetMapping
    public PageResponse<ClaimSummary> myClaims(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size,
                                               @AuthenticationPrincipal UserPrincipal user) {
        return claimQueryService.myClaims(user.id(), page, size);
    }

    @GetMapping("/{claimId}")
    public ClaimDetailResponse myClaim(@PathVariable UUID claimId, @AuthenticationPrincipal UserPrincipal user) {
        return claimQueryService.myClaimDetail(claimId, user.id());
    }

    // Claimant answers the officer's "request info"
    @PostMapping("/{claimId}/respond")
    public ClaimResponse respond(@PathVariable UUID claimId,
                                 @Valid @RequestBody MessageRequest request,
                                 @AuthenticationPrincipal UserPrincipal user) {
        return claimService.respondToInfoRequest(claimId, user.id(), request.message());
    }
}
