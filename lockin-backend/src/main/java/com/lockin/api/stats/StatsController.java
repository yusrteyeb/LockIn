package com.lockin.api.stats;

import com.lockin.api.config.AuthInterceptor;
import com.lockin.api.stats.dto.OverviewResponse;
import com.lockin.api.stats.dto.StatsResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping
    public StatsResponse stats(@RequestAttribute(AuthInterceptor.USER_ID) Long userId,
                               @RequestParam(defaultValue = "WEEK") StatsRange range,
                               @RequestParam(required = false) Long subjectId) {
        return statsService.stats(userId, range, subjectId);
    }

    @GetMapping("/overview")
    public OverviewResponse overview(@RequestAttribute(AuthInterceptor.USER_ID) Long userId) {
        return statsService.overview(userId);
    }
}
