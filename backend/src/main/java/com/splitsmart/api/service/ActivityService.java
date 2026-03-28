package com.splitsmart.api.service;

import com.splitsmart.api.dto.dashboard.ActivityItemResponse;
import com.splitsmart.api.entity.ActivityEvent;
import com.splitsmart.api.entity.AppUser;
import com.splitsmart.api.entity.ExpenseGroup;
import com.splitsmart.api.entity.enums.ActivityEventType;
import com.splitsmart.api.repository.ActivityEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ActivityService {

    private final ActivityEventRepository activityEventRepository;

    public ActivityService(ActivityEventRepository activityEventRepository) {
        this.activityEventRepository = activityEventRepository;
    }

    @Transactional
    public void logEvent(ExpenseGroup group, AppUser actor, ActivityEventType eventType, String title, String description) {
        ActivityEvent event = new ActivityEvent();
        event.setGroup(group);
        event.setActor(actor);
        event.setEventType(eventType);
        event.setTitle(title);
        event.setDescription(description);
        event.setCreatedAt(Instant.now());
        activityEventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public List<ActivityItemResponse> getGroupActivity(Long groupId) {
        return activityEventRepository.findTop20ByGroupIdOrderByCreatedAtDesc(groupId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ActivityItemResponse> getActivityForGroups(List<Long> groupIds) {
        if (groupIds.isEmpty()) {
            return List.of();
        }
        return activityEventRepository.findTop30ByGroupIdInOrderByCreatedAtDesc(groupIds).stream()
                .map(this::toResponse)
                .toList();
    }

    private ActivityItemResponse toResponse(ActivityEvent event) {
        return new ActivityItemResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getEventType().name(),
                event.getCreatedAt(),
                event.getGroup() == null ? null : event.getGroup().getId(),
                event.getGroup() == null ? null : event.getGroup().getName(),
                event.getActor().getFullName()
        );
    }
}
