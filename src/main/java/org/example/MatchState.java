package org.example;

import java.util.UUID;

public final class MatchState {
    private final UUID id;
    private final String homeTeam;
    private final String awayTeam;
    private final long startOrder;
    private int homeScore;
    private int awayScore;

    public MatchState(UUID id, String homeTeam, String awayTeam, long startOrder) {
        this.id = id;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.startOrder = startOrder;
    }

    public UUID getId() {
        return id;
    }

    public String getHomeTeam() {
        return homeTeam;
    }

    public String getAwayTeam() {
        return awayTeam;
    }

    public long getStartOrder() {
        return startOrder;
    }

    public void updateScore(int homeScore, int awayScore) {
        this.homeScore = homeScore;
        this.awayScore = awayScore;
    }

    public boolean hasTeam(String team) {
        return homeTeam.equals(team) || awayTeam.equals(team);
    }

    public long getTotalScore() {
        return (long) homeScore + awayScore;
    }

    public Match snapshot() {
        return new Match(id, homeTeam, awayTeam, homeScore, awayScore);
    }
}
