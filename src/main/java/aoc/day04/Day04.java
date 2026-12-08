package aoc.day04;

import aoc.core.Input;
import aoc.core.Solution;

import java.util.Arrays;

/** https://adventofcode.com/2026/day/4 */
public class Day04 implements Solution {

    @Override
    public Object part1(Input input) {
        int total = 0;
        for (String barcode : input.lines()) {
            total += fewestInstructions(barcode);
        }
        return total;
    }

    /**
     * Tries 1 instruction, then 2, then 3... and returns the first count that can print the barcode.
     * Giving one instruction per position always works, so the loop always finds an answer.
     */
    static int fewestInstructions(String barcode) {
        for (int count = 1; count <= barcode.length(); count++) {
            if (canPrint(barcode, count)) {
                return count;
            }
        }
        return barcode.length();
    }

    /**
     * Can {@code count} instructions print this barcode?
     *
     * <p>The printer repeats its instructions, so position 0 of the barcode is printed by
     * instruction 0, position 1 by instruction 1, ... and after the last instruction it starts
     * again from instruction 0. In short: position {@code i} is printed by instruction
     * {@code i % count}.
     *
     * <p>We try to write down the instructions. Every readable color in the barcode tells us
     * what one instruction must be. If two colors need the same instruction to be different
     * things, it can't be done.
     */
    static boolean canPrint(String barcode, int count) {
        // The instructions we are writing down. '?' means "not decided yet".
        char[] instructions = new char[count];
        Arrays.fill(instructions, '?');

        for (int i = 0; i < barcode.length(); i++) {
            char color = barcode.charAt(i);
            if (color == '?') {
                continue; // any instruction is fine here
            }

            int n = i % count; // the instruction that prints position i

            if (instructions[n] == '?') {
                instructions[n] = color;  // first time we learn this instruction: write it down
            } else if (instructions[n] != color) {
                return false;             // it was already decided as a different color
            }
        }
        return true;
    }

    /** All the lines glued together are one long barcode; same question as part 1. */
    @Override
    public Object part2(Input input) {
        String longBarcode = String.join("", input.lines());
        return fewestInstructions(longBarcode);
    }
}
