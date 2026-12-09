package aoc.day08;

import aoc.core.Input;
import aoc.core.Solution;

/**
 * https://adventofcode.com/2026/day/8
 *
 * <p>A short seed is extended step by step: on step N, the N letters starting at the Nth
 * letter are copied, reversed, to the end. The password is a slice of the long string.
 */
public class Day08 implements Solution {

    /** The three values from the input. Start counts from 1, like the puzzle ("the 60th letter"). */
    record Parameters(String seed, long start, int length) {
    }

    /** Builds the string until it reaches the password, then cuts the password out. */
    @Override
    public Object part1(Input input) {
        Parameters parameters = parse(input);
        int start = Math.toIntExact(parameters.start()); // a String can't be longer than an int anyway
        int end = start - 1 + parameters.length();        // where the password ends, counting from 0
        String longString = extend(parameters.seed(), end);
        return longString.substring(start - 1, end);
    }

    // ---------------------------------------------------------------- Part 2

    private static final long EXTRA_START = 100_000_000_000_000L;

    /**
     * Same question, but the password starts 100 trillion letters later. A string that long can't
     * be built, so each password letter is traced back to the seed instead.
     */
    @Override
    public Object part2(Input input) {
        Parameters parameters = parse(input);
        long first = parameters.start() + EXTRA_START - 1; // counting from 0
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < parameters.length(); i++) {
            password.append(letterAt(parameters.seed(), first + i));
        }
        return password.toString();
    }

    /**
     * The letter at {@code position} (counting from 0) of the extended string, without building it.
     *
     * <p>Every letter after the seed is a copy of an earlier letter. Step N appends a block of N
     * letters, and letter j of that block (counting from 0) is a copy of the letter at position
     * 2N − 2 − j, because the N letters starting at position N − 1 are copied in reverse.
     * So: find the block the position is in, jump to the letter it was copied from, and repeat
     * until the position is inside the seed.
     *
     * <p>Each jump goes from about N²/2 back to about 2N, so the position shrinks to roughly its
     * square root every time: even from 10^18 it takes only about 5 jumps. O(log log position)
     * time, O(1) memory.
     */
    static char letterAt(String seed, long position) {
        long p = position;
        while (p >= seed.length()) {
            long step = stepThatWrote(seed.length(), p);
            long blockStart = seed.length() + (step - 1) * step / 2; // length before this step
            long j = p - blockStart;                                  // place inside the block
            long copiedFrom = 2 * step - 2 - j;
            if (copiedFrom >= blockStart) {
                // Only possible with a 1-letter seed: the letter to copy doesn't exist yet.
                throw new IllegalStateException("The seed is too short to run step " + step);
            }
            p = copiedFrom;
        }
        return seed.charAt((int) p);
    }

    /**
     * Which step appended the letter at {@code position} (counting from 0, at or after the seed).
     *
     * <p>After N steps the string has seedLength + N(N+1)/2 letters, so the answer is the
     * smallest N with N(N+1)/2 &gt; position − seedLength. Math.sqrt gives a very close guess;
     * the two small loops fix the last step or so that floating point might be off by.
     */
    static long stepThatWrote(int seedLength, long position) {
        long k = position - seedLength;
        long step = (long) Math.sqrt(2.0 * k);
        while (step * (step + 1) / 2 <= k) {
            step++; // guess too small
        }
        while (step > 1 && (step - 1) * step / 2 > k) {
            step--; // guess too big
        }
        return step;
    }

    /**
     * Runs the steps on the seed until the string has at least {@code minimumLength} letters.
     *
     * <p>Step N copies the N letters starting at the Nth letter. Counting from 0 (as Java does),
     * those are positions N−1 to 2N−2. Reading them from the last to the first appends them in
     * reverse order.
     *
     * <p>Time and memory O(minimumLength): every letter up to the password is built and stored.
     */
    static String extend(String seed, int minimumLength) {
        StringBuilder text = new StringBuilder(seed);
        int step = 1;
        while (text.length() < minimumLength) {
            int first = step - 1;    // position of the Nth letter
            int last = 2 * step - 2; // position of the last of the N letters
            if (last >= text.length()) {
                // Only possible with a 1-letter seed: step 2 would need letters that don't exist yet.
                throw new IllegalStateException("The seed is too short to run step " + step);
            }
            for (int i = last; i >= first; i--) { // from last to first: reversed
                text.append(text.charAt(i));
            }
            step++;
        }
        return text.toString();
    }

    /**
     * Reads the three lines:
     * <pre>
     * Seed: abcde
     * Password start: 60
     * Password length: 8
     * </pre>
     */
    static Parameters parse(Input input) {
        String seed = null;
        long start = 0;
        int length = 0;
        for (String line : input.lines()) {
            String[] parts = line.split(":");
            String label = parts[0].trim();
            String value = parts[1].trim();
            switch (label) {
                case "Seed" -> seed = value;
                case "Password start" -> start = Long.parseLong(value);
                case "Password length" -> length = Integer.parseInt(value);
                default -> throw new IllegalArgumentException("Unrecognised line: " + line);
            }
        }
        return new Parameters(seed, start, length);
    }
}
