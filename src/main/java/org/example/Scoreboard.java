package org.example;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class Scoreboard {
    private final Map<UUID, MatchState> matches = new HashMap<>();
    private long nextStartOrder;

    public synchronized UUID startMatch(String homeTeam, String awayTeam) {
        String home = normalizeTeamName(homeTeam);
        String away = normalizeTeamName(awayTeam);
        if (home.equals(away)) {
            throw new ScoreboardException("A team cannot play itself");
        }
        for (MatchState match : matches.values()) {
            if (match.hasTeam(home) || match.hasTeam(away)) {
                throw new ScoreboardException("A team is already in an active match");
            }
        }

        UUID id = UUID.randomUUID();
        matches.put(id, new MatchState(id, home, away, nextStartOrder++));
        return id;
    }

    public synchronized void updateScore(UUID matchId, int homeScore, int awayScore) {
        if (homeScore < 0 || awayScore < 0) {
            throw new ScoreboardException("Scores cannot be negative");
        }
        MatchState match = activeMatch(matchId);
        match.homeScore = homeScore;
        match.awayScore = awayScore;
    }

    public synchronized void finishMatch(UUID matchId) {
        activeMatch(matchId);
        matches.remove(matchId);
    }

    public synchronized List<Match> getSummary() {
        return matches.values().stream()
                .sorted(Comparator.comparingLong(MatchState::getTotalScore).reversed()
                        .thenComparing(Comparator.comparingLong(MatchState::getStartOrder).reversed()))
                .map(MatchState::snapshot)
                .toList();
    }

    public synchronized Match getMatch(String homeTeam, String awayTeam) {
        String home = normalizeTeamName(homeTeam);
        String away = normalizeTeamName(awayTeam);
        return matches.values().stream()
                .filter(match -> match.homeTeam.equals(home) && match.awayTeam.equals(away))
                .findFirst()
                .map(MatchState::snapshot)
                .orElseThrow(() -> new ScoreboardException("No active match found for those teams"));
    }

    private MatchState activeMatch(UUID matchId) {
        if (matchId == null) {
            throw new ScoreboardException("Match ID cannot be null");
        }
        MatchState match = matches.get(matchId);
        if (match == null) {
            throw new ScoreboardException("No active match found for ID " + matchId);
        }
        return match;
    }

    private static String normalizeTeamName(String teamName) {
        if (teamName == null) {
            throw new ScoreboardException("Team name cannot be null");
        }
        String normalized = teamName.trim();
        if (normalized.isEmpty()) {
            throw new ScoreboardException("Team name cannot be blank");
        }
        return normalized;
    }

    private static final class MatchState {
        private final UUID id;
        private final String homeTeam;
        private final String awayTeam;
        private final long startOrder;
        private int homeScore;
        private int awayScore;

        private MatchState(UUID id, String homeTeam, String awayTeam, long startOrder) {
            this.id = id;
            this.homeTeam = homeTeam;
            this.awayTeam = awayTeam;
            this.startOrder = startOrder;
        }

        private boolean hasTeam(String team) {
            return homeTeam.equals(team) || awayTeam.equals(team);
        }

        private long getTotalScore() {
            return (long) homeScore + awayScore;
        }

        private long getStartOrder() {
            return startOrder;
        }

        private Match snapshot() {
            return new Match(id, homeTeam, awayTeam, homeScore, awayScore);
        }
    }
}
