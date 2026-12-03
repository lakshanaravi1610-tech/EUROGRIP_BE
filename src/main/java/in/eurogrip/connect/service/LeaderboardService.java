package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.LeaderboardEntry;
import in.eurogrip.connect.dto.LeaderboardMetric;
import in.eurogrip.connect.dto.LeaderboardPage;
import in.eurogrip.connect.dto.LeaderboardPeriod;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LeaderboardService {

    private static final int PAGE_SIZE = 20;
    private static final int MAX_PAGE = 100000;
    private static final String QUERY = """
            select rank_position, shop_name, city, state, tyres_sold, profit, points_earned
            from public.subscription_leaderboard(?, ?, ?, ?, ?, ?, ?)
            """;

    private final JdbcTemplate jdbcTemplate;
    private final RlsContextService rlsContext;

    public LeaderboardService(JdbcTemplate jdbcTemplate, RlsContextService rlsContext) {
        this.jdbcTemplate = jdbcTemplate;
        this.rlsContext = rlsContext;
    }

    @Transactional(readOnly = true)
    public LeaderboardPage find(
            LeaderboardPeriod period,
            LeaderboardMetric metric,
            String state,
            String city,
            int requestedPage) {
        rlsContext.setCurrentUserContext("MECHANIC", "ADMIN");
        if (period == null || metric == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a leaderboard period and ranking.");
        }
        int page = Math.max(0, Math.min(requestedPage, MAX_PAGE));
        LocalDate today = LocalDate.now();
        LocalDate fromDate = period.startDate(today);
        String normalizedState = normalizeFilter(state);
        String normalizedCity = normalizeFilter(city);
        List<LeaderboardEntry> rows = jdbcTemplate.query(
                QUERY,
                (result, row) -> mapEntry(result),
                fromDate,
                today,
                normalizedState,
                normalizedCity,
                metric.name().toLowerCase(java.util.Locale.ROOT),
                PAGE_SIZE + 1,
                page * PAGE_SIZE);
        boolean hasNext = rows.size() > PAGE_SIZE;
        List<LeaderboardEntry> entries = hasNext ? rows.subList(0, PAGE_SIZE) : rows;
        return new LeaderboardPage(entries, page, hasNext);
    }

    private static LeaderboardEntry mapEntry(ResultSet result) throws SQLException {
        return new LeaderboardEntry(
                result.getLong("rank_position"),
                result.getString("shop_name"),
                result.getString("city"),
                result.getString("state"),
                result.getLong("tyres_sold"),
                result.getBigDecimal("profit"),
                result.getLong("points_earned"));
    }

    private static String normalizeFilter(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Location filters must be 100 characters or fewer.");
        }
        return normalized;
    }
}
