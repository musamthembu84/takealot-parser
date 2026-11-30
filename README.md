# Takealot Robot Instruction Parser

A solution to the "Loadshedding and robots don't mix" take-home challenge: find the corrupted lines in a
bracket-based instruction file, and complete the unfinished ones.

## Requirements

- Java 17 or later
- No Gradle install needed, because the wrapper (`./gradlew`) is included. The first run downloads Gradle
  and the test dependencies, so it needs an internet connection.

## Running

From the project root (on Windows, use `gradlew.bat` instead of `./gradlew`):

```bash
# Solve the bundled challenge input
./gradlew run -q

# Solve a different input file (use an absolute path, or one relative to the project root)
./gradlew run -q --args="'/path/to/input.txt'"

# Run the tests
./gradlew test
```

Output for the bundled input:

```
Step 1 - syntax error score: 112569
Step 2 - middle completion score: 1566000981142
```

The test report is written to `build/reports/tests/test/index.html`.

## Input format

One instruction per line, made up of the characters `()[]{}<>`. Blank lines, surrounding whitespace and a
byte order mark at the start of the file are ignored. Any other character stops the program with an error.

## How it works

### Classifying a line

Each line is read left to right while keeping a stack of the closing characters still expected:

1. On an opening character, push its matching closer onto the stack.
2. On a closing character, compare it with the top of the stack. If they match, pop it. If they don't (or
   the stack is empty), the line is **corrupted**, and reading stops at this first illegal character.
3. At the end of the line, an empty stack means the line is **valid**. Otherwise it is **incomplete**, and
   the stack read from top to bottom is the string that completes it.

For example, `[({` leaves `}`, `)`, `]` on the stack (top first), so its completion is `})]`.

This takes O(n) time and O(n) space for a line of n characters.

### Step 1: syntax error score

Add up the points for the first illegal character of every corrupted line.

| Character | `)` | `]`  | `}`   | `>`     |
|-----------|-----|------|-------|---------|
| Points    | 3   | 11   | 107   | 10037   |

### Step 2: middle completion score

Corrupted lines are discarded. For each incomplete line, start at 0 and, for every character of its
completion string, multiply the score by 7 and add the character's points.

| Character | `)` | `]` | `}` | `>` |
|-----------|-----|-----|-----|-----|
| Points    | 11  | 13  | 17  | 19  |

The scores are then sorted and the middle one is the answer. The challenge guarantees an odd number of
incomplete lines. Scores are stored as `long` because they exceed the 32-bit integer range.

## Project structure

```
src/main/java/co/za/takealot/
├── Main.java                  Entry point: reads the input and prints both answers
├── InstructionSubsystem.java  Analyses all lines and computes the two results
├── LineAnalyzer.java          Classifies a single line using a stack
├── LineResult.java            Sealed result type: Valid, Corrupted or Incomplete
└── Scorer.java                Point tables and scoring rules
src/main/resources/
└── challenge-input.txt        The challenge input
src/test/java/co/za/takealot/
└── InstructionSubsystemTest.java
```

## Tests

The tests cover the worked example from the challenge (10161 and 16254664), the expected answers for the
full input, and edge cases such as a closer with nothing open, unexpected characters, blank lines and a
byte order mark.
