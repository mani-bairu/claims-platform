package com.manideep.claims.notifications.repository;

import com.manideep.claims.notifications.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    // Claimants and managers: personal notifications only
    Page<Notification> findByUserId(UUID userId, Pageable pageable);

    // Officers: personal notifications + their team's
    Page<Notification> findByUserIdOrTeamId(UUID userId, String teamId, Pageable pageable);
}
