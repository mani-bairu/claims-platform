package com.manideep.claims.shared.websocket;

import java.util.UUID;

/**
 * The small "something changed" signal pushed to browsers.
 * It is NOT the data: on receiving it, the frontend reloads the screen with a normal REST GET.
 */
public record LiveMessage(String type, UUID claimId, String claimNumber, String message) {
}
