package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class MatchStateTest {
    @Test
    void exposesInitialValuesAndZeroScoreSnapshot() {
        UUID id = UUID.randomUUID();
        MatchState state = new MatchState(id, "Home", "Away", 17);

        assertEquals(id, state.getId());
        assertEquals("Home", state.getHomeTeam());
        assertEquals("Away", state.getAwayTeam());
        assertEquals(17, state.getStartOrder());
        assertEquals(0, state.getTotalScore());
        assertEquals(new Match(id, "Home", "Away", 0, 0), state.snapshot());
    }

    @Test
    void recognizesEitherTeamWithCaseSensitiveNames() {
        MatchState state = new MatchState(UUID.randomUUID(), "Home", "Away", 0);

        assertTrue(state.hasTeam("Home"));
        assertTrue(state.hasTeam("Away"));
        assertFalse(state.hasTeam("home"));
        assertFalse(state.hasTeam("Other"));
    }

    @Test
    void updatesScoresAndKeepsEarlierSnapshotsUnchanged() {
        MatchState state = new MatchState(UUID.randomUUID(), "Home", "Away", 0);
        Match initial = state.snapshot();

        state.updateScore(4, 3);

        assertEquals(7, state.getTotalScore());
        assertEquals(new Match(state.getId(), "Home", "Away", 4, 3), state.snapshot());
        assertEquals(0, initial.homeScore());
        assertEquals(0, initial.awayScore());
    }

    @Test
    void calculatesTotalsWithoutIntegerOverflow() {
        MatchState state = new MatchState(UUID.randomUUID(), "Home", "Away", 0);
        state.updateScore(Integer.MAX_VALUE, Integer.MAX_VALUE);

        assertEquals(4_294_967_294L, state.getTotalScore());
    }
}
