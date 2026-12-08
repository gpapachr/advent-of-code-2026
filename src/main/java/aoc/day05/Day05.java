package aoc.day05;

import aoc.core.Input;
import aoc.core.Solution;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.LongUnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** https://adventofcode.com/2026/day/5 */
public class Day05 implements Solution {

    /** Matches one button like "[*7]" and captures what's inside the brackets: "*7". */
    private static final Pattern BUTTON = Pattern.compile("\\[([^]]+)]");

    /** The screen shows at most four digits. */
    private static final long DISPLAY_MAX = 9999;

    /** Every number reachable in at most 3 presses. */
    @Override
    public Object part1(Input input) {
        return sumOfReachableNumbers(parseButtons(input.raw()), 3);
    }

    /**
     * Every number reachable in any number of presses, on a screen of at most four digits.
     * Same search as part 1 with two differences: no limit on presses, and every button is
     * wrapped so that it does nothing when its result wouldn't fit on the screen.
     */
    @Override
    public Object part2(Input input) {
        List<LongUnaryOperator> buttons = new ArrayList<>();
        for (LongUnaryOperator button : parseButtons(input.raw())) {
            buttons.add(withDisplayLimit(button));
        }
        return sumOfReachableNumbers(buttons, Integer.MAX_VALUE);
    }

    /** The same button, except that it leaves the number unchanged if its result has more than four digits. */
    static LongUnaryOperator withDisplayLimit(LongUnaryOperator button) {
        return number -> {
            long result = button.applyAsLong(number);
            return result > DISPLAY_MAX ? number : result;
        };
    }

    /**
     * Presses the buttons round by round, starting from 0, and adds up every distinct number
     * reached within {@code maxPresses} presses.
     *
     * <p>Round 1 presses every button once on the starting 0. Each later round presses every
     * button on the numbers that were <em>new</em> in the round before. A number seen earlier
     * has already had its presses explored, so pressing it again would find nothing new.
     *
     * <p>The search also stops early when a round finds no new numbers at all. That is what
     * makes an unlimited number of presses finish: with a four-digit screen there are at most
     * 10,000 numbers, so the new ones run out.
     */
    static long sumOfReachableNumbers(List<LongUnaryOperator> buttons, int maxPresses) {
        Set<Long> seen = new HashSet<>();    // every number reached so far, in any round
        Set<Long> current = new HashSet<>(); // the numbers that were new in the latest round
        current.add(0L);
        seen.add(0L);

        for (int press = 1; press <= maxPresses && !current.isEmpty(); press++) {
            Set<Long> next = new HashSet<>();
            for (long number : current) {
                for (LongUnaryOperator button : buttons) {
                    long result = button.applyAsLong(number);
                    if (seen.add(result)) { // add() returns false if it was already there
                        next.add(result);
                    }
                }
            }
            current = next;
        }

        long sum = 0;
        for (long number : seen) {
            sum += number;
        }
        return sum;
    }

    /** Reads every "[...]" in the text, in order, and turns each into a button. */
    static List<LongUnaryOperator> parseButtons(String text) {
        List<LongUnaryOperator> buttons = new ArrayList<>();
        Matcher matcher = BUTTON.matcher(text);
        while (matcher.find()) {
            buttons.add(parseButton(matcher.group(1)));
        }
        return buttons;
    }

    /**
     * Turns the text inside one button's brackets into what the button does to the display:
     * a function from the current number to the new number.
     */
    static LongUnaryOperator parseButton(String label) {
        if (label.equals("oct")) {
            // Write the number in octal, then read those digits as a normal number: 9 -> "11" -> 11.
            return number -> Long.parseLong(Long.toOctalString(number));
        }
        if (label.equals("bksp")) {
            // Dropping the last digit is dividing by 10: 119 -> 11, and 7 -> 0.
            return number -> number / 10;
        }
        if (label.contains("->")) {
            // "1->9": replace every digit 1 with 9: 11 -> 99.
            String from = label.substring(0, label.indexOf("->"));
            String to = label.substring(label.indexOf("->") + 2);
            return number -> Long.parseLong(Long.toString(number).replace(from, to));
        }
        if (label.startsWith("*")) {
            long factor = Long.parseLong(label.substring(1));
            // multiplyExact throws instead of silently overflowing past the long range.
            return number -> Math.multiplyExact(number, factor);
        }
        if (label.startsWith("/")) {
            long divisor = Long.parseLong(label.substring(1));
            return number -> number / divisor; // whole numbers: rounds down
        }
        // A plain digit like "7": append it, except that 0 is replaced (0 -> 7, not 07).
        long digit = Long.parseLong(label);
        return number -> number == 0 ? digit : Long.parseLong(number + label);
    }
}
