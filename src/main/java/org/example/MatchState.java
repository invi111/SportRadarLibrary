package org.example;

import java.util.UUID;

final class MatchState {
    private final UUID id;
    private final String homeTeam;
    private final String awayTeam;
    private final long startOrder;
    private int homeScore;
    private int awayScore;

    MatchState(UUID id, String homeTeam, String awayTeam, long startOrder) {
        this.id = id;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.startOrder = startOrder;
    }

    String getHomeTeam() {
        return homeTeam;
    }

    String getAwayTeam() {
        return awayTeam;
    }

    void updateScore(int homeScore, int awayScore) {
        this.homeScore = homeScore;
        this.awayScore = awayScore;
    }

    boolean hasTeam(String team) {
        return homeTeam.equals(team) || awayTeam.equals(team);
    }

    long getTotalScore() {
        return (long) homeScore + awayScore;
    }

    long getStartOrder() {
        return startOrder;
    }

    Match snapshot() {
        return new Match(id, homeTeam, awayTeam, homeScore, awayScore);
    }
}
