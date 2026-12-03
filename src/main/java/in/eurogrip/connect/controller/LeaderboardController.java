package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.LeaderboardMetric;
import in.eurogrip.connect.dto.LeaderboardPage;
import in.eurogrip.connect.dto.LeaderboardPeriod;
import in.eurogrip.connect.service.LeaderboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @GetMapping("/leaderboard")
    public String leaderboard(
            @RequestParam(defaultValue = "WEEK") LeaderboardPeriod period,
            @RequestParam(defaultValue = "SALES") LeaderboardMetric metric,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        LeaderboardPage results = leaderboardService.find(period, metric, state, city, page);
        model.addAttribute("leaderboard", results);
        model.addAttribute("period", period);
        model.addAttribute("metric", metric);
        model.addAttribute("state", state == null ? "" : state);
        model.addAttribute("city", city == null ? "" : city);
        return "leaderboard";
    }
}
