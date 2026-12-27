package org.example;

import java.util.UUID;
import lombok.Value;

@Value
public class Match {
    UUID id;
    String homeTeam;
    String awayTeam;
    int homeScore;
    int awayScore;
}
