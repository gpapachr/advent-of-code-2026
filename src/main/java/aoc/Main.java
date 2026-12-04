package aoc;

import aoc.core.AocCalendar;
import aoc.core.DayScaffolder;
import aoc.core.Input;
import aoc.core.InputDownloader;
import aoc.core.SolutionRunner;

import java.nio.file.Path;

/**
 * Entry point. Usage: {@code ./run.sh [day]}
 *
 * <ol>
 *   <li>Works out the day: the argument, or today's puzzle if it's December.</li>
 *   <li>Downloads {@code inputs/dayNN.txt} if it isn't there yet (only once per day).</li>
 *   <li>Creates {@code aoc.dayNN.DayNN} and its test from templates if they don't exist yet.</li>
 *   <li>If the solution class is compiled, runs part 1 and part 2 on the input.</li>
 * </ol>
 */
public final class Main {

    private static final Path PROJECT_ROOT = Path.of("").toAbsolutePath();

    public static void main(String[] args) {
        try {
            int day = args.length > 0 ? AocCalendar.parseDay(args[0]) : AocCalendar.today();
            AocCalendar.requireUnlocked(day);

            System.out.printf("Advent of Code %d, day %d%n", AocCalendar.YEAR, day);

            Path inputFile = new InputDownloader(PROJECT_ROOT).ensureInput(day);
            boolean created = new DayScaffolder(PROJECT_ROOT).scaffold(day);

            if (created) {
                System.out.println("Day scaffolded. Implement part1/part2, then run again.");
                return;
            }
            new SolutionRunner().run(day, Input.fromFile(inputFile));
        } catch (AocException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    /** An expected failure that ends the program with a message instead of a stack trace. */
    public static final class AocException extends RuntimeException {
        public AocException(String message) {
            super(message);
        }

        public AocException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
