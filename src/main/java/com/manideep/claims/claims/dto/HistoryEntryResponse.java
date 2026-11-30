package com.manideep.claims.claims.dto;

import java.time.Instant;
import java.util.UUID;

public record HistoryEntryResponse(String fromStatus, String toStatus, UUID changedBy, String note, Instant changedAt) {
}