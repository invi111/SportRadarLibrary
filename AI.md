# AI use

AI assistance was used for requirement analysis, design choices, implementation, and test coverage. The final implementation was reviewed against the PDF requirements and the agreed API.

## Prompt history

1. User asked for the PDF to be reviewed and for a parallel work plan.
2. User selected separate implementation and tester agents and asked the main session to coordinate them.
3. User chose a UUID returned by `startMatch` as the match handle; `getMatch` by home/away names as the additional operation; and a custom exception extending `IllegalArgumentException` for invalid calls.
4. User chose thread-safe operations, absolute score replacement, and rejection when either team is already active. Lookup is active-only and requires exact home/away order.
5. User chose Lombok, JUnit 5, Java 25, and Maven Wrapper.
6. User asked to implement the plan.

## Tools and context

- The artifact guiding the work was `ODDS and Data - JAVA Coding Task.pdf`.
- The main AI session coordinated two agents: one implemented production classes and one implemented JUnit tests. The main session handled Maven configuration, documentation, and integration.
- Context7 was used to check current Lombok Maven annotation processor setup, JUnit Jupiter Maven setup, and Maven Wrapper usage.
- The Maven Wrapper scripts were taken from the official Apache Maven Wrapper 3.3.4 distribution; the wrapper pins Maven 3.10.3.
- The PDF's example ordering was used as the primary acceptance scenario.
