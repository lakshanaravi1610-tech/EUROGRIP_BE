package in.eurogrip.connect.dto;

import java.util.List;

public record LeaderboardPage(List<LeaderboardEntry> entries, int page, boolean hasNext) {

    public LeaderboardPage {
        entries = List.copyOf(entries);
    }
}
