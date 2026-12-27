package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;

class ScoreboardTest {
    @Test
    void ordersMatchesByTotalThenMostRecentStartLikeTheExample() {
        Scoreboard scoreboard = new Scoreboard();
        UUID mexico = scoreboard.startMatch("Mexico", "Canada");
        UUID spain = scoreboard.startMatch("Spain", "Brazil");
        UUID germany = scoreboard.startMatch("Germany", "France");
        UUID uruguay = scoreboard.startMatch("Uruguay", "Italy");
        UUID argentina = scoreboard.startMatch("Argentina", "Australia");

        scoreboard.updateScore(mexico, 0, 5);
        scoreboard.updateScore(spain, 10, 2);
        scoreboard.updateScore(germany, 2, 2);
        scoreboard.updateScore(uruguay, 6, 6);
        scoreboard.updateScore(argentina, 3, 1);

        assertEquals(
                List.of("Uruguay", "Spain", "Mexico", "Argentina", "Germany"),
                scoreboard.getSummary().stream().map(Match::getHomeTeam).toList());
    }

    @Test
    void startsAtZeroAndScoreUpdatesReplaceBothTotals() {
        Scoreboard scoreboard = new Scoreboard();
        UUID id = scoreboard.startMatch("Home", "Away");

        Match started = scoreboard.getSummary().get(0);
        assertEquals(0, started.getHomeScore());
        assertEquals(0, started.getAwayScore());

        scoreboard.updateScore(id, 4, 3);
        scoreboard.updateScore(id, 2, 1);

        Match match = scoreboard.getSummary().get(0);
        assertEquals(2, match.getHomeScore());
        assertEquals(1, match.getAwayScore());
    }

    @Test
    void looksUpActiveMatchByExactHomeAwayOrder() {
        Scoreboard scoreboard = new Scoreboard();
        UUID id = scoreboard.startMatch(" Home ", " Away ");
        scoreboard.updateScore(id, 2, 1);

        Match match = scoreboard.getMatch("Home", "Away");
        assertEquals(id, match.getId());
        assertEquals(2, match.getHomeScore());
        assertEquals(1, match.getAwayScore());
        assertThrows(ScoreboardException.class, () -> scoreboard.getMatch("Away", "Home"));
        assertThrows(ScoreboardException.class, () -> scoreboard.getMatch("home", "Away"));
        assertThrows(ScoreboardException.class, () -> scoreboard.getMatch(null, "Away"));

        scoreboard.finishMatch(id);
        assertThrows(ScoreboardException.class, () -> scoreboard.getMatch("Home", "Away"));
    }

    @Test
    void finishingRemovesMatchFromActiveSummary() {
        Scoreboard scoreboard = new Scoreboard();
        UUID id = scoreboard.startMatch("Home", "Away");
        scoreboard.finishMatch(id);

        assertEquals(0, scoreboard.getSummary().size());
        assertThrows(ScoreboardException.class, () -> scoreboard.updateScore(id, 1, 0));
        assertThrows(ScoreboardException.class, () -> scoreboard.finishMatch(id));
    }

    @Test
    void rejectsInvalidNamesScoresAndMatchIds() {
        Scoreboard scoreboard = new Scoreboard();

        assertThrows(ScoreboardException.class, () -> scoreboard.startMatch(null, "Away"));
        assertThrows(ScoreboardException.class, () -> scoreboard.startMatch(" ", "Away"));
        assertThrows(ScoreboardException.class, () -> scoreboard.startMatch("Same", "Same"));
        UUID active = scoreboard.startMatch("Home", "Away");
        assertThrows(ScoreboardException.class, () -> scoreboard.startMatch("Away", "Other"));
        assertThrows(ScoreboardException.class, () -> scoreboard.updateScore(active, -1, 0));
        assertThrows(ScoreboardException.class, () -> scoreboard.updateScore(null, 0, 0));
        assertThrows(ScoreboardException.class, () -> scoreboard.updateScore(UUID.randomUUID(), 1, 0));
        assertThrows(ScoreboardException.class, () -> scoreboard.finishMatch(null));
        assertThrows(ScoreboardException.class, () -> scoreboard.finishMatch(UUID.randomUUID()));
    }

    @Test
    void supportsConcurrentOperationsWithoutLosingMatches() throws Exception {
        Scoreboard scoreboard = new Scoreboard();
        int matchCount = 8;
        List<Callable<UUID>> starts = new ArrayList<>();
        for (int i = 0; i < matchCount; i++) {
            int matchNumber = i;
            starts.add(() -> {
                UUID id = scoreboard.startMatch("Home " + matchNumber, "Away " + matchNumber);
                scoreboard.updateScore(id, matchNumber, matchNumber + 1);
                return id;
            });
        }

        try (var executor = Executors.newFixedThreadPool(matchCount)) {
            var results = executor.invokeAll(starts);
            for (int matchNumber = 0; matchNumber < matchCount; matchNumber++) {
                String homeTeam = "Home " + matchNumber;
                Match match = scoreboard.getSummary().stream()
                        .filter(active -> active.getHomeTeam().equals(homeTeam))
                        .findFirst()
                        .orElseThrow();
                assertEquals(homeTeam, match.getHomeTeam());
                assertEquals(matchNumber, match.getHomeScore());
                assertEquals(matchNumber + 1, match.getAwayScore());
                assertEquals(results.get(matchNumber).get(), match.getId());
            }
        }

        assertEquals(matchCount, scoreboard.getSummary().size());
    }
}
