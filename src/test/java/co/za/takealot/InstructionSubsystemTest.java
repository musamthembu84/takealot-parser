package co.za.takealot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class InstructionSubsystemTest {

    private static final List<String> EXAMPLE = List.of(
            "[({(<(())[]>[[{[]{<()<>>",
            "[(()[<>])]({[<{<<[]>>(",
            "{([(<{}[<>[]}>{[]{[(<()>",
            "(((({<>}<{<{<>}{[]{[]{}",
            "[[<[([]))<([[{}[[()]]]",
            "[{[{({}]{}}([{[{{{}}([]",
            "{<[[]]>}<{[{[{[]{()[[[]",
            "[<(<(<(<{}))><([]([]()",
            "<{([([[(<>()){}]>(<<{{",
            "<{([{{}}[<[[[<>{}]]]>[]]");

    private final LineAnalyzer analyzer = new LineAnalyzer();

    @Test
    void exampleSyntaxErrorScore() {
        assertEquals(10161, new InstructionSubsystem(EXAMPLE).syntaxErrorScore());
    }

    @Test
    void exampleMiddleCompletionScore() {
        assertEquals(16254664, new InstructionSubsystem(EXAMPLE).middleCompletionScore());
    }

    @Test
    void challengeInputMatchesExpectedAnswers() throws IOException {
        InstructionSubsystem subsystem = new InstructionSubsystem(readChallengeInput());
        assertEquals(112569, subsystem.syntaxErrorScore());
        assertEquals(1566000981142L, subsystem.middleCompletionScore());
    }

    @Test
    void validLine() {
        assertInstanceOf(LineResult.Valid.class, analyzer.analyze("[<>({}){}[([])<>]]"));
        assertInstanceOf(LineResult.Valid.class, analyzer.analyze("(((((((((())))))))))"));
    }

    @Test
    void corruptedLineReportsFirstIllegalCharacter() {
        assertEquals(new LineResult.Corrupted(')', ']'), analyzer.analyze("(]"));
        assertEquals(new LineResult.Corrupted('}', '>'), analyzer.analyze("{()()()>"));
        assertEquals(new LineResult.Corrupted(']', ')'), analyzer.analyze("[[<[([]))<([[{}[[()]]]"));
    }

    @Test
    void closerWithNothingOpenIsCorrupted() {
        assertEquals(new LineResult.Corrupted('\0', ')'), analyzer.analyze("())"));
    }

    @Test
    void incompleteLineProducesCompletion() {
        assertEquals(new LineResult.Incomplete("])}>"), analyzer.analyze("<{([{{}}[<[[[<>{}]]]>[]]"));
    }

    @Test
    void completionScoring() {
        assertEquals(5136, Scorer.completionScore("])}>"));
        assertEquals(232978, Scorer.completionScore(")}>]})"));
    }

    @Test
    void unknownCharacterIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> analyzer.analyze("(a)"));
    }

    @Test
    void blankLinesAndByteOrderMarkAreIgnored() {
        InstructionSubsystem subsystem = new InstructionSubsystem(List.of("\uFEFF(]", "", "  ", "[("));
        assertEquals(11, subsystem.syntaxErrorScore());
        assertEquals(Scorer.completionScore(")]"), subsystem.middleCompletionScore());
    }

    private static List<String> readChallengeInput() throws IOException {
        try (InputStream in = InstructionSubsystemTest.class.getResourceAsStream("/challenge-input.txt")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        }
    }
}
