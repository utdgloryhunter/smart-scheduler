package com.splitsmart.api.controller;

import com.splitsmart.api.dto.analytics.AnalyticsResponse;
import com.splitsmart.api.service.AnalyticsService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/summary")
    public AnalyticsResponse getSummary(@AuthenticationPrincipal UserDetails principal,
                                        @RequestParam(defaultValue = "6") int months) {
        return analyticsService.getSummary(principal.getUsername(), months);
    }
}
