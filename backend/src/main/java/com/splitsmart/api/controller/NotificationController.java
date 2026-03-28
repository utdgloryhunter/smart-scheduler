package com.splitsmart.api.controller;

import com.splitsmart.api.dto.notification.NotificationResponse;
import com.splitsmart.api.service.NotificationService;
import com.splitsmart.api.service.UserContextService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserContextService userContextService;

    public NotificationController(NotificationService notificationService, UserContextService userContextService) {
        this.notificationService = notificationService;
        this.userContextService = userContextService;
    }

    @GetMapping
    public List<NotificationResponse> getNotifications(@AuthenticationPrincipal UserDetails principal) {
        Long userId = userContextService.getRequiredUserByEmail(principal.getUsername()).getId();
        return notificationService.getNotificationsForUser(userId);
    }

    @PostMapping("/{notificationId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@PathVariable Long notificationId,
                         @AuthenticationPrincipal UserDetails principal) {
        notificationService.markRead(notificationId, userContextService.getRequiredUserByEmail(principal.getUsername()));
    }
}
