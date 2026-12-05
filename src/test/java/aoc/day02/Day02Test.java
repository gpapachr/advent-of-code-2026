package aoc.day02;

import aoc.core.Input;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day02Test {

    // r -> o: 1, o -> b: 3, b -> b: 6, b -> v: 1, v -> b: 5
    private static final Input EXAMPLE = Input.of("""
            obbvb
            """);

    private static final String EXPECTED_1 = "16";

    private final Day02 day = new Day02();

    @Test
    void part1Example() {
        assertEquals(EXPECTED_1, String.valueOf(day.part1(EXAMPLE)));
    }

    @Test
    void stepsWrapAroundTheTrack() {
        assertEquals(1, Day02.stepsTo(0, 1)); // r -> o: next letter
        assertEquals(6, Day02.stepsTo(4, 4)); // b -> b: full lap
        assertEquals(5, Day02.stepsTo(5, 4)); // v -> b: around the end
        assertEquals(1, Day02.stepsTo(5, 0)); // v -> r: wraps to the start
    }

    @ParameterizedTest
    @CsvSource({
            "rybryb, 32",              // rrbbyy: 6+6, 4+6, 4+6
            "vrvbvg, 33",              // rvvvbg: 6, 5+6+6, 5, 5
            "groovyyoyo, 55",
            "roygbvroygbvroygbv, 103",
    })
    void part2Examples(String program, long expected) {
        assertEquals(expected, day.part2(Input.of(program)));
    }
}
