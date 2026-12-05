package aoc.day02;

import aoc.core.Input;
import aoc.core.Solution;

/**
 * https://adventofcode.com/2026/day/2
 *
 * <p>The track is {@code roygbv} repeating forever, so it is stored once and treated as a
 * ring: walking off the end of the string continues from its start.
 */
public class Day02 implements Solution {

    private static final String PATTERN = "roygbv";
    private static final int LAP = PATTERN.length();

    /** Total steps the robot walks to follow the whole program, starting on the first {@code r}. */
    @Override
    public Object part1(Input input) {
        String program = input.raw().strip();

        int position = PATTERN.indexOf('r');
        long distance = 0;
        for (int i = 0; i < program.length(); i++) {
            int target = indexOf(program.charAt(i));
            distance += stepsTo(position, target);
            position = target;
        }
        return distance;
    }

    /**
     * Steps forward from {@code from} to the next occurrence of {@code to} on the ring:
     * 1 to 6, never 0. The same letter again means a full lap of 6.
     *
     * <p>{@code to - from} is the plain difference, from -5 to 5. Adding {@code LAP - 1}
     * and taking {@code % LAP} folds it into 0..5, and the {@code + 1} turns that into 1..6.
     * So moving to the very next letter is 1, and "same letter" lands on 6 instead of 0.
     */
    static int stepsTo(int from, int to) {
        return (to - from + LAP - 1) % LAP + 1;
    }

    private static int indexOf(char letter) {
        int index = PATTERN.indexOf(letter);
        if (index < 0) {
            throw new IllegalArgumentException("Not a track letter: '" + letter + "'");
        }
        return index;
    }

    /**
     * Total steps when the program is reordered so every instruction moves the robot as far
     * as possible.
     *
     * <p>From position {@code p}, the same color is 6 steps away, the color one before
     * {@code p} on the track 5, two before 4, and so on. So the farthest move is always the
     * first color, going backwards from {@code p}, that still has instructions left.
     *
     * <p>Once the robot lands on a color, that color again is a full lap (6, the maximum), so
     * it uses up every copy before moving on. The program therefore becomes at most 6 groups,
     * one per color, and only the counts per color matter.
     */
    @Override
    public Object part2(Input input) {
        String program = input.raw().strip();

        // How many instructions of each color: counts[i] is for PATTERN.charAt(i).
        int[] counts = new int[LAP];
        for (int i = 0; i < program.length(); i++) {
            counts[indexOf(program.charAt(i))]++;
        }

        int position = PATTERN.indexOf('r');
        long distance = 0;
        int remaining = program.length();
        while (remaining > 0) {
            int color = farthestColorLeft(position, counts);
            // First one walks to it, every further copy is one more full lap.
            distance += stepsTo(position, color) + (long) LAP * (counts[color] - 1);
            remaining -= counts[color];
            counts[color] = 0;
            position = color;
        }
        return distance;
    }

    /** Walks backwards from {@code position} (6, 5, 4... steps away) to the first color with instructions left. */
    private static int farthestColorLeft(int position, int[] counts) {
        for (int back = 0; back < LAP; back++) {
            int color = (position - back + LAP) % LAP;
            if (counts[color] > 0) {
                return color;
            }
        }
        throw new IllegalStateException("No instructions left");
    }
}
