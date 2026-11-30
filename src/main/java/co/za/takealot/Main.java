package co.za.takealot;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

public class Main {

    private static final String DEFAULT_RESOURCE = "/challenge-input.txt";

    /** Usage: Main [path-to-input]. Defaults to the bundled challenge input. */
    public static void main(String[] args) {
        InstructionSubsystem subsystem = args.length > 0
                ? InstructionSubsystem.fromFile(Path.of(args[0]))
                : new InstructionSubsystem(readBundledInput());

        System.out.println("Step 1 - syntax error score: " + subsystem.syntaxErrorScore());
        System.out.println("Step 2 - middle completion score: " + subsystem.middleCompletionScore());
    }

    private static List<String> readBundledInput() {
        try (InputStream in = Main.class.getResourceAsStream(DEFAULT_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource " + DEFAULT_RESOURCE);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
