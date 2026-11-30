package com.manideep.claims.shared.websocket;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * The "microphone": sends a signal to everyone listening on a channel.
 * SimpMessagingTemplate is created by Spring; convertAndSend = turn into JSON AND send.
 */
@Component
@RequiredArgsConstructor
public class RealtimePublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public void toUser(UUID userId, LiveMessage message) {
        messagingTemplate.convertAndSend("/topic/user/" + userId, message);
    }

    public void toTeam(String teamId, LiveMessage message) {
        messagingTemplate.convertAndSend("/topic/team/" + teamId, message);
    }

    public void toDashboard(LiveMessage message) {
        messagingTemplate.convertAndSend("/topic/dashboard", message);
    }
}
