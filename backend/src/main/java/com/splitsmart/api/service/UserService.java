package com.splitsmart.api.service;

import com.splitsmart.api.dto.user.ProfileResponse;
import com.splitsmart.api.dto.user.UpdateProfileRequest;
import com.splitsmart.api.entity.AppUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserContextService userContextService;
    private final NotificationService notificationService;
    private final ActivityService activityService;

    public UserService(UserContextService userContextService,
                       NotificationService notificationService,
                       ActivityService activityService) {
        this.userContextService = userContextService;
        this.notificationService = notificationService;
        this.activityService = activityService;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(String email) {
        AppUser user = userContextService.getRequiredUserByEmail(email);
        return toProfile(user);
    }

    @Transactional
    public ProfileResponse updateProfile(String email, UpdateProfileRequest request) {
        AppUser user = userContextService.getRequiredUserByEmail(email);
        user.setFullName(request.fullName().trim());
        user.setCurrencyPreference(request.currencyPreference().trim().toUpperCase());
        user.setTimezone(request.timezone().trim());
        return toProfile(user);
    }

    private ProfileResponse toProfile(AppUser user) {
        return new ProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getAvatarColor(),
                user.getCurrencyPreference(),
                user.getTimezone(),
                notificationService.countUnread(user.getId())
        );
    }
}
