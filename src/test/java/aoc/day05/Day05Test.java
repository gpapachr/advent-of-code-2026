package aoc.day05;

import aoc.core.Input;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day05Test {

    private static final Input EXAMPLE = Input.of("""
            [9] [*9] [/2] [1->9] [oct] [bksp]
            """);

    private static final String EXPECTED_1 = "4268";

    private final Day05 day = new Day05();

    @Test
    void part1Example() {
        assertEquals(EXPECTED_1, String.valueOf(day.part1(EXAMPLE)));
    }

    @Test
    void eachButtonType() {
        assertEquals(9, Day05.parseButton("9").applyAsLong(0));      // 0 is replaced, not 09
        assertEquals(99, Day05.parseButton("9").applyAsLong(9));     // append
        assertEquals(81, Day05.parseButton("*9").applyAsLong(9));
        assertEquals(4, Day05.parseButton("/2").applyAsLong(9));     // rounds down
        assertEquals(99, Day05.parseButton("1->9").applyAsLong(11)); // every 1 becomes 9
        assertEquals(5, Day05.parseButton("0->5").applyAsLong(0));   // works on the starting 0
        assertEquals(11, Day05.parseButton("oct").applyAsLong(9));   // 9 in octal is "11"
        assertEquals(11, Day05.parseButton("bksp").applyAsLong(119));
        assertEquals(0, Day05.parseButton("bksp").applyAsLong(7));   // one digit becomes 0
    }

    @Test
    void part2Example() {
        assertEquals("35332647", String.valueOf(day.part2(EXAMPLE)));
    }

    @Test
    void buttonDoesNothingPastFourDigits() {
        var timesTwo = Day05.withDisplayLimit(Day05.parseButton("*2"));
        assertEquals(8192, timesTwo.applyAsLong(4096)); // still four digits
        assertEquals(8192, timesTwo.applyAsLong(8192)); // 16384 won't fit: no effect
    }
}
