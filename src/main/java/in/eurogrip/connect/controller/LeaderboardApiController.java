package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.LeaderboardMetric;
import in.eurogrip.connect.dto.LeaderboardPage;
import in.eurogrip.connect.dto.LeaderboardPeriod;
import in.eurogrip.connect.service.LeaderboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardApiController {

    private final LeaderboardService leaderboardService;

    public LeaderboardApiController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @GetMapping
    public LeaderboardPage leaderboard(
            @RequestParam(defaultValue = "WEEK") LeaderboardPeriod period,
            @RequestParam(defaultValue = "SALES") LeaderboardMetric metric,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") int page) {
        return leaderboardService.find(period, metric, state, city, page);
    }
}
