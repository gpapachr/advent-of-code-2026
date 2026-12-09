package aoc.day08;

import aoc.core.Input;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class Day08Test {

    private static final Input EXAMPLE = Input.of("""
            Seed: abcde
            Password start: 60
            Password length: 8
            """);

    private static final String EXPECTED_1 = "dceacbed";

    private final Day08 day = new Day08();

    @Test
    void part1Example() {
        assertEquals(EXPECTED_1, String.valueOf(day.part1(EXAMPLE)));
    }

    @Test
    void stepsFromThePuzzle() {
        // Each string is the result after one more step; extend stops as soon as it's long enough.
        assertEquals("abcdea", Day08.extend("abcde", 6));                           // step 1
        assertEquals("abcdeacb", Day08.extend("abcde", 8));                         // step 2
        assertEquals("abcdeacbedc", Day08.extend("abcde", 11));                     // step 3
        assertEquals("abcdeacbedccaed", Day08.extend("abcde", 15));                 // step 4
        assertEquals("abcdeacbedccaedebcaecdebcaaccdebc", Day08.extend("abcde", 33)); // step 7
        assertEquals("abcdeacbedccaedebcaecdebcaaccdebcdeaccdebbedeaccdeacbedeaccdceacbedeacc", Day08.extend("abcde", 71));                                         // step 11
    }

    @Test
    void oneLetterSeedIsTooShort() {
        assertThrows(IllegalStateException.class, () -> Day08.extend("a", 10));
    }

    @Test
    void part2Example() {
        assertEquals("edebcaac", String.valueOf(day.part2(EXAMPLE)));
    }

    @Test
    void traceBackMatchesTheBuiltStringEverywhere() {
        // Build a long string the simple way, then check every single letter against the trace-back.
        for (String seed : new String[]{"abcde", "xy", "roygbv"}) {
            String built = Day08.extend(seed, 200_000);
            for (int position = 0; position < built.length(); position++) {
                assertEquals(built.charAt(position), Day08.letterAt(seed, position),
                        "seed " + seed + ", position " + position);
            }
        }
    }

    @Test
    void stepThatWroteEachPosition() {
        // Seed "abcde": step 1 wrote position 5, step 2 positions 6-7, step 3 positions 8-10.
        assertEquals(1, Day08.stepThatWrote(5, 5));
        assertEquals(2, Day08.stepThatWrote(5, 6));
        assertEquals(2, Day08.stepThatWrote(5, 7));
        assertEquals(3, Day08.stepThatWrote(5, 8));
        assertEquals(3, Day08.stepThatWrote(5, 10));
        assertEquals(4, Day08.stepThatWrote(5, 11));
    }

    @Test
    void traceBackRefusesAOneLetterSeed() {
        // Seed "a": step 2 copies positions 1-2, but position 2 is the first letter step 2 itself writes.
        assertThrows(IllegalStateException.class, () -> Day08.letterAt("a", 2));
    }
}
