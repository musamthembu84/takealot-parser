package co.za.takealot;

/**
 * Outcome of analysing a single instruction line.
 */
public sealed interface LineResult {

    /** The line is fully balanced. */
    record Valid() implements LineResult {
    }

    /** A block was closed with the wrong character; {@code found} is the first illegal one. */
    record Corrupted(char expected, char found) implements LineResult {
    }

    /** The line has no illegal characters but ends with blocks still open; {@code completion} closes them. */
    record Incomplete(String completion) implements LineResult {
    }
}
