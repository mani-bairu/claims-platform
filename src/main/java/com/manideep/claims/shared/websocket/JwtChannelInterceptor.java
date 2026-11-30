package com.manideep.claims.shared.websocket;

import com.manideep.claims.shared.security.JwtService;
import com.manideep.claims.shared.security.Role;
import com.manideep.claims.shared.security.UserPrincipal;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * WebSocket security:
 *   CONNECT   -> the browser must send "Authorization: Bearer <JWT>"; we validate it.
 *   SUBSCRIBE -> a claimant may only listen to their own channel; officers to their team; managers to all.
 */
@Component
@RequiredArgsConstructor
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String header = accessor.getFirstNativeHeader("Authorization");
            if (header == null || !header.startsWith("Bearer ")) {
                throw new AccessDeniedException("Missing token");
            }
            try {
                UserPrincipal user = jwtService.parseToken(header.substring(7));
                accessor.setUser(new UsernamePasswordAuthenticationToken(user, null, user.authorities()));
            } catch (JwtException | IllegalArgumentException e) {
                throw new AccessDeniedException("Invalid token");
            }
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            UserPrincipal user = currentUser(accessor);
            String destination = accessor.getDestination();
            if (user == null || destination == null || !canSubscribe(user, destination)) {
                throw new AccessDeniedException("Not allowed to subscribe to " + destination);
            }
        }
        return message;
    }

    private boolean canSubscribe(UserPrincipal user, String destination) {
        if (destination.startsWith("/topic/user/")) {
            return destination.equals("/topic/user/" + user.id());
        }
        if (destination.startsWith("/topic/team/")) {
            return user.role() == Role.MANAGER
                    || (user.role() == Role.OFFICER && destination.equals("/topic/team/" + user.teamId()));
        }
        if (destination.equals("/topic/dashboard")) {
            return user.role() == Role.MANAGER;
        }
        return false;
    }

    private UserPrincipal currentUser(StompHeaderAccessor accessor) {
        if (accessor.getUser() instanceof UsernamePasswordAuthenticationToken token
                && token.getPrincipal() instanceof UserPrincipal user) {
            return user;
        }
        return null;
    }
}
