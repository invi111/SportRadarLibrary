# Live Football World Cup Scoreboard

A small Java library for tracking multiple football matches in progress.

## Use

```java
Scoreboard scoreboard = new Scoreboard();
UUID matchId = scoreboard.startMatch("Mexico", "Canada");
scoreboard.updateScore(matchId, 0, 5);

List<Match> matches = scoreboard.getSummary();
Match match = scoreboard.getMatch("Mexico", "Canada");

scoreboard.finishMatch(matchId);
```

`Match` is an immutable snapshot. The scoreboard exposes these operations:

- `startMatch(homeTeam, awayTeam)` starts at 0–0 and returns a UUID handle.
- `updateScore(matchId, homeScore, awayScore)` replaces both score totals.
- `finishMatch(matchId)` removes the match from the active scoreboard.
- `getSummary()` returns active matches ordered by total score descending, then most recently started first.
- `getMatch(homeTeam, awayTeam)` returns an active match by exact home and away order.

Invalid inputs and unknown or finished matches throw `ScoreboardException`, a subtype of `IllegalArgumentException`.

## Assumptions and reasoning

- Team names are trimmed, then compared case-sensitively. A team cannot play itself or appear in more than one active match.
- Scores are non-negative integers. Updates set the full score so corrected scores can move up or down.
- Finished matches are removed; this library does not retain match history.
- Each public operation is synchronized so concurrent callers cannot observe partial updates. Summary and lookup results are immutable snapshots.
- Start sequence, rather than wall-clock time, breaks total-score ties. It gives deterministic ordering even when matches start close together.
- `getMatch` complements UUID-based updates with a direct active-match lookup by team names.
- No abstraction layers introduced due to simplicity, introduction of those would have been an overkill.

## Build and tests

The project targets Java 25. Maven Wrapper pins the build to Maven 3.10.3:

```sh
./mvnw test
```

On Windows, run `mvnw.cmd test`.

Lombok is a provided compile-time dependency used only for the immutable `Match` value type. Tests use JUnit Jupiter.
