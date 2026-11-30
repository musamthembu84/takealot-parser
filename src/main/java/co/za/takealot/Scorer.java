package co.za.takealot;

import java.util.List;
import java.util.Map;

/**
 * Implements the playbook's scoring rules.
 */
public final class Scorer {

    private static final Map<Character, Long> SYNTAX_ERROR_POINTS = Map.of(
            ')', 3L,
            ']', 11L,
            '}', 107L,
            '>', 10037L);

    private static final Map<Character, Long> COMPLETION_POINTS = Map.of(
            ')', 11L,
            ']', 13L,
            '}', 17L,
            '>', 19L);

    private Scorer() {
    }

    /** Points for the first illegal character of a corrupted line. */
    public static long syntaxErrorScore(char illegal) {
        return SYNTAX_ERROR_POINTS.get(illegal);
    }

    /** Running score (multiply by 7, then add the character's points) of a completion string. */
    public static long completionScore(String completion) {
        long score = 0;
        for (char c : completion.toCharArray()) {
            score = score * 7 + COMPLETION_POINTS.get(c);
        }
        return score;
    }

    /** Median of an odd-sized list of scores. */
    public static long middleScore(List<Long> scores) {
        if (scores.isEmpty()) {
            throw new IllegalArgumentException("No scores to take the middle of");
        }
        List<Long> sorted = scores.stream().sorted().toList();
        return sorted.get(sorted.size() / 2);
    }
}
