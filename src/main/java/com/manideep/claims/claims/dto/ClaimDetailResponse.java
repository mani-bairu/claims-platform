package com.manideep.claims.claims.dto;

import java.util.List;

public record ClaimDetailResponse(ClaimResponse claim, List<HistoryEntryResponse> history) {
}