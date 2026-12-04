package aoc.day01;

import aoc.core.Input;
import aoc.core.Solution;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * https://adventofcode.com/2026/day/1
 *
 * <p>Both parts rank the IDs by how often they appear and multiply the top 3:
 * part 1 the most common, part 2 the least common. The counting is done once
 * and shared; only the ranking order differs. Ties go to the smaller ID.
 */
public class Day01 implements Solution {

    private static final int TOP = 3;

    /** How many times an ID appears in the input. */
    private record IdCount(int id, int count) {
    }

    /** Highest count first; on equal counts, smaller ID first. */
    private static final Comparator<IdCount> MOST_COMMON =
            Comparator.comparingInt(IdCount::count).reversed()
                      .thenComparingInt(IdCount::id);

    /** Lowest count first; on equal counts, smaller ID first. */
    private static final Comparator<IdCount> LEAST_COMMON =
            Comparator.comparingInt(IdCount::count)
                      .thenComparingInt(IdCount::id);

    /** The input the counts were built from, so both parts can share them. */
    private Input countedInput;
    private Map<Integer, Integer> counts;

    /** Multiplies the three most common IDs. O(n + k) time, O(k) space. */
    @Override
    public Object part1(Input input) {
        return multiplyTop(countsOf(input), MOST_COMMON);
    }

    /** Multiplies the three least common IDs, reusing part 1's counts. O(k) more time. */
    @Override
    public Object part2(Input input) {
        return multiplyTop(countsOf(input), LEAST_COMMON);
    }

    /**
     * How many times each ID appears. The lines are read and counted only the first
     * time an input is seen; a later call with the same input reuses the map.
     */
    private Map<Integer, Integer> countsOf(Input input) {
        if (input != countedInput) {
            Map<Integer, Integer> fresh = new HashMap<>();
            for (String line : input.lines()) {
                fresh.merge(Integer.parseInt(line.trim()), 1, Integer::sum);
            }
            counts = fresh;
            countedInput = input;
        }
        return counts;
    }

    /**
     * One pass over the distinct IDs keeping the best 3 according to {@code order},
     * then multiplies their IDs (long: the product can exceed int).
     */
    private static long multiplyTop(Map<Integer, Integer> counts, Comparator<IdCount> order) {
        IdCount[] top = new IdCount[TOP];
        counts.forEach((id, count) -> insertIntoTop(top, new IdCount(id, count), order));

        return Arrays.stream(top)
                     .filter(Objects::nonNull)
                     .mapToLong(IdCount::id)
                     .reduce(1, (a, b) -> a * b);
    }

    /**
     * Puts {@code candidate} in its place among the best so far, if it belongs there,
     * shifting the lower ones down one slot and dropping the last. Empty slots are null.
     */
    private static void insertIntoTop(IdCount[] top, IdCount candidate, Comparator<IdCount> order) {
        for (int slot = 0; slot < TOP; slot++) {
            if (top[slot] == null || order.compare(candidate, top[slot]) < 0) {
                System.arraycopy(top, slot, top, slot + 1, TOP - 1 - slot);
                top[slot] = candidate;
                return;
            }
        }
    }
}
