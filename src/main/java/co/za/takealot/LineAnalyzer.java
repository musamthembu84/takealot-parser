package co.za.takealot;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

/**
 * Classifies instruction lines as valid, corrupted or incomplete using a stack of expected closers.
 * Runs in O(n) time and space per line.
 */
public final class LineAnalyzer {

    private static final Map<Character, Character> CLOSER_FOR_OPENER = Map.of(
            '(', ')',
            '[', ']',
            '{', '}',
            '<', '>');

    /**
     * @throws IllegalArgumentException if the line contains a character that is not a bracket
     */
    public LineResult analyze(String line) {
        Deque<Character> expectedClosers = new ArrayDeque<>();

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            Character closer = CLOSER_FOR_OPENER.get(c);
            if (closer != null) {
                expectedClosers.push(closer);
            } else if (CLOSER_FOR_OPENER.containsValue(c)) {
                // A closer with nothing open is also a mismatch; there is no expected character.
                if (expectedClosers.isEmpty() || expectedClosers.peek() != c) {
                    char expected = expectedClosers.isEmpty() ? '\0' : expectedClosers.peek();
                    return new LineResult.Corrupted(expected, c);
                }
                expectedClosers.pop();
            } else {
                throw new IllegalArgumentException(
                        "Unexpected character '%s' at index %d".formatted(c, i));
            }
        }

        if (expectedClosers.isEmpty()) {
            return new LineResult.Valid();
        }
        StringBuilder completion = new StringBuilder(expectedClosers.size());
        expectedClosers.forEach(completion::append); // iterates from top of stack, i.e. innermost first
        return new LineResult.Incomplete(completion.toString());
    }
}
