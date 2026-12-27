# AI use

AI assistance was used for requirement analysis, design choices, implementation, and test coverage. The final implementation was reviewed against the PDF requirements and the agreed API.

## Prompt history

1. User asked for the PDF to be reviewed and for a parallel work plan.
2. User selected separate implementation and tester agents and asked the main session to coordinate them.
3. User chose a UUID returned by `startMatch` as the match handle; `getMatch` by home/away names as the additional operation; and a custom exception extending `IllegalArgumentException` for invalid calls.
4. User chose thread-safe operations, absolute score replacement, and rejection when either team is already active. Lookup is active-only and requires exact home/away order.
5. User chose Lombok, JUnit 5, Java 25, and Maven Wrapper.
6. User asked to implement the plan.
7. User requested extracting `MatchState` from `Scoreboard` into its own package-private class file.
8. User requested documenting the session's skills, plugins, agents, and hooks, then committing and pushing the work.
9. User requested broader happy-path, failure, and scenario coverage, including tests for public `MatchState` behavior.
10. The main session expanded the JUnit suite and added a dedicated `MatchStateTest` class.

## Skills, plugins, agents, and hooks

- The artifact guiding the work was `ODDS and Data - JAVA Coding Task.pdf`.
- Skills used: `pdf-to-text` to extract the task PDF and `ponytail` for the coding workflow.
- Plugins and tools used: Nutrient PDF-to-Text CLI, Context7 MCP for current Lombok/JUnit/Maven Wrapper docs, and web search for release versions. Git, shell, and patch tools handled repository edits and verification.
- Agent panes used: `scoreboard_implementation` owned production classes and `scoreboard_tests` owned JUnit tests. The main session handled API decisions, Maven configuration, documentation, integration, and commits.
- Hooks: no active Git hooks or configured hooks path were found; no hooks ran during this session.
- The Maven Wrapper scripts were taken from the official Apache Maven Wrapper 3.3.4 distribution; the wrapper pins Maven 3.10.3.
- The PDF's example ordering was used as the primary acceptance scenario.
