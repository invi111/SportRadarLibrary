package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;

class ScoreboardTest {
    @Test
    void startsEmptyAndStartsMultipleUniqueMatchesAtZero() {
        Scoreboard scoreboard = new Scoreboard();
        assertEquals(List.of(), scoreboard.getSummary());

        UUID firstId = scoreboard.startMatch("Home 1", "Away 1");
        UUID secondId = scoreboard.startMatch(" Home 2 ", " Away 2 ");

        assertNotEquals(firstId, secondId);
        assertEquals(2, scoreboard.getSummary().size());
        Match first = scoreboard.getMatch("Home 1", "Away 1");
        Match second = scoreboard.getMatch("Home 2", "Away 2");
        assertEquals(0, first.homeScore());
        assertEquals(0, first.awayScore());
        assertEquals(0, second.homeScore());
        assertEquals(0, second.awayScore());
    }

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
                scoreboard.getSummary().stream().map(Match::homeTeam).toList());
    }

    @Test
    void putsMostRecentlyStartedMatchFirstWhenTotalsTie() {
        Scoreboard scoreboard = new Scoreboard();
        scoreboard.startMatch("Earlier", "Team A");
        scoreboard.startMatch("Later", "Team B");
        scoreboard.updateScore(scoreboard.getMatch("Earlier", "Team A").id(), 2, 2);
        scoreboard.updateScore(scoreboard.getMatch("Later", "Team B").id(), 1, 3);

        assertEquals(List.of("Later", "Earlier"),
                scoreboard.getSummary().stream().map(Match::homeTeam).toList());
    }

    @Test
    void replacesBothScoresAndLeavesEarlierSnapshotsUnchanged() {
        Scoreboard scoreboard = new Scoreboard();
        UUID id = scoreboard.startMatch("Home", "Away");
        Match started = scoreboard.getSummary().get(0);

        scoreboard.updateScore(id, 4, 3);
        scoreboard.updateScore(id, 2, 1);
        Match updated = scoreboard.getSummary().get(0);

        assertEquals(0, started.homeScore());
        assertEquals(0, started.awayScore());
        assertEquals(2, updated.homeScore());
        assertEquals(1, updated.awayScore());

        scoreboard.updateScore(id, 0, 0);
        assertEquals(0, scoreboard.getSummary().get(0).homeScore());
        assertEquals(0, scoreboard.getSummary().get(0).awayScore());
    }

    @Test
    void reordersSummaryWhenScoresChange() {
        Scoreboard scoreboard = new Scoreboard();
        UUID first = scoreboard.startMatch("First", "First Away");
        UUID second = scoreboard.startMatch("Second", "Second Away");

        scoreboard.updateScore(first, 5, 0);
        scoreboard.updateScore(second, 1, 1);
        assertEquals("First", scoreboard.getSummary().get(0).homeTeam());

        scoreboard.updateScore(second, 6, 0);
        assertEquals("Second", scoreboard.getSummary().get(0).homeTeam());
    }

    @Test
    void looksUpActiveMatchByTrimmedExactHomeAwayOrder() {
        Scoreboard scoreboard = new Scoreboard();
        UUID id = scoreboard.startMatch(" Home ", " Away ");
        scoreboard.updateScore(id, 2, 1);

        Match match = scoreboard.getMatch("Home", "Away");
        assertEquals(id, match.id());
        assertEquals(2, match.homeScore());
        assertEquals(1, match.awayScore());
        assertThrows(ScoreboardException.class, () -> scoreboard.getMatch("Away", "Home"));
        assertThrows(ScoreboardException.class, () -> scoreboard.getMatch("home", "Away"));
        assertThrows(ScoreboardException.class, () -> scoreboard.getMatch("Missing", "Team"));
        assertThrows(ScoreboardException.class, () -> scoreboard.getMatch(null, "Away"));
        assertThrows(ScoreboardException.class, () -> scoreboard.getMatch("Home", null));
        assertThrows(ScoreboardException.class, () -> scoreboard.getMatch(" ", "Away"));
        assertThrows(ScoreboardException.class, () -> scoreboard.getMatch("Home", " "));
    }

    @Test
    void finishingRemovesMatchAndAllowsItsTeamsToStartAgain() {
        Scoreboard scoreboard = new Scoreboard();
        UUID id = scoreboard.startMatch("Home", "Away");
        scoreboard.finishMatch(id);

        assertEquals(List.of(), scoreboard.getSummary());
        assertThrows(ScoreboardException.class, () -> scoreboard.getMatch("Home", "Away"));
        assertThrows(ScoreboardException.class, () -> scoreboard.updateScore(id, 1, 0));
        assertThrows(ScoreboardException.class, () -> scoreboard.finishMatch(id));

        UUID nextId = scoreboard.startMatch("Home", "Other");
        assertNotEquals(id, nextId);
        assertEquals(1, scoreboard.getSummary().size());
    }

    @Test
    void rejectsInvalidTeamNamesAndActiveTeamConflicts() {
        Scoreboard scoreboard = new Scoreboard();

        assertThrows(ScoreboardException.class, () -> scoreboard.startMatch(null, "Away"));
        assertThrows(ScoreboardException.class, () -> scoreboard.startMatch("Home", null));
        assertThrows(ScoreboardException.class, () -> scoreboard.startMatch(" ", "Away"));
        assertThrows(ScoreboardException.class, () -> scoreboard.startMatch("Home", " "));
        assertThrows(ScoreboardException.class, () -> scoreboard.startMatch("Same", "Same"));
        assertThrows(ScoreboardException.class, () -> scoreboard.startMatch("Same", " Same "));

        scoreboard.startMatch("Home", "Away");
        assertThrows(ScoreboardException.class, () -> scoreboard.startMatch("Home", "Other"));
        assertThrows(ScoreboardException.class, () -> scoreboard.startMatch("Other", "Away"));
    }

    @Test
    void rejectsNegativeScoresAndInvalidMatchIds() {
        Scoreboard scoreboard = new Scoreboard();
        UUID active = scoreboard.startMatch("Home", "Away");

        assertThrows(ScoreboardException.class, () -> scoreboard.updateScore(active, -1, 0));
        assertThrows(ScoreboardException.class, () -> scoreboard.updateScore(active, 0, -1));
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
                        .filter(active -> active.homeTeam().equals(homeTeam))
                        .findFirst()
                        .orElseThrow();
                assertEquals(homeTeam, match.homeTeam());
                assertEquals(matchNumber, match.homeScore());
                assertEquals(matchNumber + 1, match.awayScore());
                assertEquals(results.get(matchNumber).get(), match.id());
            }
        }

        assertEquals(matchCount, scoreboard.getSummary().size());
    }

    @Test
    void onlyOneConcurrentStartCanClaimTheSameTeam() throws Exception {
        Scoreboard scoreboard = new Scoreboard();
        var barrier = new CyclicBarrier(2);
        List<Callable<Boolean>> starts = List.of(
                () -> tryStartWithSharedTeam(scoreboard, barrier, "Alpha"),
                () -> tryStartWithSharedTeam(scoreboard, barrier, "Beta"));

        try (var executor = Executors.newFixedThreadPool(2)) {
            var results = executor.invokeAll(starts);
            int successfulStarts = 0;
            for (var result : results) {
                if (result.get()) {
                    successfulStarts++;
                }
            }
            assertEquals(1, successfulStarts);
        }

        assertEquals(1, scoreboard.getSummary().size());
    }

    private static boolean tryStartWithSharedTeam(
            Scoreboard scoreboard, CyclicBarrier barrier, String awayTeam) throws Exception {
        barrier.await();
        try {
            scoreboard.startMatch("Shared", awayTeam);
            return true;
        } catch (ScoreboardException expected) {
            return false;
        }
    }
}
