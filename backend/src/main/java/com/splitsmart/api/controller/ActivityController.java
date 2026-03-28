package com.splitsmart.api.controller;

import com.splitsmart.api.dto.dashboard.ActivityItemResponse;
import com.splitsmart.api.service.ActivityService;
import com.splitsmart.api.service.GroupService;
import com.splitsmart.api.service.UserContextService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/activity")
public class ActivityController {

    private final ActivityService activityService;
    private final GroupService groupService;
    private final UserContextService userContextService;

    public ActivityController(ActivityService activityService,
                              GroupService groupService,
                              UserContextService userContextService) {
        this.activityService = activityService;
        this.groupService = groupService;
        this.userContextService = userContextService;
    }

    @GetMapping
    public List<ActivityItemResponse> getActivity(@AuthenticationPrincipal UserDetails principal) {
        Long userId = userContextService.getRequiredUserByEmail(principal.getUsername()).getId();
        return activityService.getActivityForGroups(groupService.getUserGroupIds(userId));
    }
}
