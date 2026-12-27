package org.example;

import java.util.UUID;

public record Match(UUID id, String homeTeam, String awayTeam, int homeScore, int awayScore) {
}
