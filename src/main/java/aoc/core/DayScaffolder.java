package aoc.core;

import aoc.Main.AocException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Creates {@code src/main/java/aoc/dayNN/DayNN.java} and its test from templates.
 * Existing files are never overwritten.
 */
public final class DayScaffolder {

    private static final String SOLUTION_TEMPLATE = """
            package aoc.day{{NN}};

            import aoc.core.Input;
            import aoc.core.Solution;

            /** https://adventofcode.com/{{YEAR}}/day/{{D}} */
            public class Day{{NN}} implements Solution {

                @Override
                public Object part1(Input input) {
                    var lines = input.lines();
                    return null;
                }

                @Override
                public Object part2(Input input) {
                    var lines = input.lines();
                    return null;
                }
            }
            """;

    private static final String TEST_TEMPLATE = """
            package aoc.day{{NN}};

            import aoc.core.Input;
            import org.junit.jupiter.api.Disabled;
            import org.junit.jupiter.api.Test;

            import static org.junit.jupiter.api.Assertions.assertEquals;

            class Day{{NN}}Test {

                // Paste the example from the puzzle text here.
                private static final Input EXAMPLE = Input.of(\"""
                        \""");

                private final Day{{NN}} day = new Day{{NN}}();

                @Test
                @Disabled("Paste the example and its expected answer, then remove @Disabled")
                void part1Example() {
                    assertEquals("TODO", String.valueOf(day.part1(EXAMPLE)));
                }

                @Test
                @Disabled("Paste the example and its expected answer, then remove @Disabled")
                void part2Example() {
                    assertEquals("TODO", String.valueOf(day.part2(EXAMPLE)));
                }
            }
            """;

    private final Path projectRoot;

    public DayScaffolder(Path projectRoot) {
        this.projectRoot = projectRoot;
    }

    /** Returns true if the solution class was created by this call. */
    public boolean scaffold(int day) {
        String nn = "%02d".formatted(day);
        Path solution = projectRoot.resolve("src/main/java/aoc/day" + nn + "/Day" + nn + ".java");
        Path test = projectRoot.resolve("src/test/java/aoc/day" + nn + "/Day" + nn + "Test.java");

        boolean created = write(solution, fill(SOLUTION_TEMPLATE, day));
        write(test, fill(TEST_TEMPLATE, day));
        return created;
    }

    private static String fill(String template, int day) {
        return template
                .replace("{{NN}}", "%02d".formatted(day))
                .replace("{{D}}", String.valueOf(day))
                .replace("{{YEAR}}", String.valueOf(AocCalendar.YEAR));
    }

    private boolean write(Path file, String content) {
        if (Files.exists(file)) {
            return false;
        }
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, content);
        } catch (IOException e) {
            throw new AocException("Could not create " + file, e);
        }
        System.out.println("Created: " + projectRoot.relativize(file));
        return true;
    }
}
