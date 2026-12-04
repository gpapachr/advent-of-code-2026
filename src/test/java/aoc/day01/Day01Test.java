package aoc.day01;

import aoc.core.Input;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day01Test {

    private static final Input EXAMPLE = Input.of("""
            57
            57
            55
            57
            76
            78
            57
            45
            43
            78
            43
            76
            43
            78
            57
            45
            57
            76
            43
            43
            76
            """);

    private static final String EXPECTED_1 = "186276";

    private static final String EXPECTED_2 = "193050";

    private final Day01 day = new Day01();

    @Test
    void part1Example() {
        assertEquals(EXPECTED_1, String.valueOf(day.part1(EXAMPLE)));
    }

    @Test
    void part2Example() {
        assertEquals(EXPECTED_2, String.valueOf(day.part2(EXAMPLE)));
    }

    @Test
    void bothPartsOnOneInstanceShareTheCounts() {
        assertEquals(EXPECTED_1, String.valueOf(day.part1(EXAMPLE)));
        assertEquals(EXPECTED_2, String.valueOf(day.part2(EXAMPLE)));
    }
}
