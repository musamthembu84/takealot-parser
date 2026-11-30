package co.za.takealot;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Solves both steps of the challenge for a set of instruction lines.
 */
public final class InstructionSubsystem {

    private static final char BYTE_ORDER_MARK = '﻿';

    private final List<LineResult> results;

    public InstructionSubsystem(List<String> lines) {
        LineAnalyzer analyzer = new LineAnalyzer();
        this.results = lines.stream()
                .map(InstructionSubsystem::normalise)
                .filter(line -> !line.isEmpty())
                .map(analyzer::analyze)
                .toList();
    }

    public static InstructionSubsystem fromFile(Path path) {
        try {
            return new InstructionSubsystem(Files.readAllLines(path));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + path, e);
        }
    }

    /** Step 1: total syntax error score of the corrupted lines. */
    public long syntaxErrorScore() {
        return results.stream()
                .filter(LineResult.Corrupted.class::isInstance)
                .map(LineResult.Corrupted.class::cast)
                .mapToLong(c -> Scorer.syntaxErrorScore(c.found()))
                .sum();
    }

    /** Step 2: middle completion score across the incomplete lines. */
    public long middleCompletionScore() {
        List<Long> scores = results.stream()
                .filter(LineResult.Incomplete.class::isInstance)
                .map(LineResult.Incomplete.class::cast)
                .map(i -> Scorer.completionScore(i.completion()))
                .toList();
        return Scorer.middleScore(scores);
    }

    /** Strips a leading byte order mark and surrounding whitespace. */
    private static String normalise(String line) {
        if (!line.isEmpty() && line.charAt(0) == BYTE_ORDER_MARK) {
            line = line.substring(1);
        }
        return line.strip();
    }
}
