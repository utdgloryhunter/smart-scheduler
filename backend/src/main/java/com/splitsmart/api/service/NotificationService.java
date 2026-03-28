package com.splitsmart.api.service;

import com.splitsmart.api.dto.notification.NotificationResponse;
import com.splitsmart.api.entity.AppUser;
import com.splitsmart.api.entity.Notification;
import com.splitsmart.api.entity.enums.NotificationType;
import com.splitsmart.api.exception.ResourceNotFoundException;
import com.splitsmart.api.exception.UnauthorizedException;
import com.splitsmart.api.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void createNotification(AppUser user, NotificationType type, String title, String body, String link) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setBody(body);
        notification.setLink(link);
        notification.setRead(false);
        notification.setCreatedAt(Instant.now());
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsForUser(Long userId) {
        return notificationRepository.findTop10ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markRead(Long notificationId, AppUser currentUser) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You cannot modify this notification");
        }
        notification.setRead(true);
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getBody(),
                notification.getType().name(),
                notification.isRead(),
                notification.getCreatedAt(),
                notification.getLink()
        );
    }
}
