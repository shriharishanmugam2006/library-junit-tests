# Library unit tests

JUnit 5 tests for the library manager, the bugs they found, and the fixes.

## Run
```
mvn test
```

## Test report
Tests run: 17, Failures: 0 (passing on GitHub Actions).

![tests](https://github.com/shriharishanmugam2006/library-junit-tests/actions/workflows/tests.yml/badge.svg)

## Bugs found
| # | Test | Bug | Fix |
|---|---|---|---|
| 1 | borrowedBookCannotBeBorrowedAgain | Another member could take a borrowed book | Refuse any borrowed book |
| 2 | dueDateIsFourteenDaysLater | Due date was 13 days | Add 14 days |
| 3 | returningAvailableBookIsRefused | Available book could be returned | Refuse it |
| 4 | searchIgnoresCase | Search was case sensitive | Compare in lower case |
| 5 | emptyFileLoadsNothing | Empty file crashed | Check for no lines |
| 6 | duplicateIdKeepsFirstBook | Last duplicate won, with no warning | Keep the first and warn |
