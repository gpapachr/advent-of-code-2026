package aoc.core;

import aoc.Main.AocException;

import java.lang.reflect.InvocationTargetException;
import java.util.function.Function;

/** Loads {@code aoc.dayNN.DayNN} and runs both parts with timing. */
public final class SolutionRunner {

    public void run(int day, Input input) {
        Solution solution = load(day);
        runPart("Part 1", solution::part1, input);
        runPart("Part 2", solution::part2, input);
    }

    private static Solution load(int day) {
        String className = "aoc.day%02d.Day%02d".formatted(day, day);
        try {
            Class<?> type = Class.forName(className);
            return (Solution) type.getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException e) {
            throw new AocException(className + " is not compiled. Run through ./run.sh so it compiles first.");
        } catch (ReflectiveOperationException | ClassCastException e) {
            throw new AocException(className + " must implement Solution and have a no-arg constructor", e);
        }
    }

    private static void runPart(String label, Function<Input, Object> part, Input input) {
        long start = System.nanoTime();
        Object answer = part.apply(input);
        double millis = (System.nanoTime() - start) / 1_000_000.0;

        if (answer == null) {
            System.out.printf("%s: not solved yet%n", label);
        } else {
            System.out.printf("%s: %s   (%.2f ms)%n", label, answer, millis);
        }
    }
}
