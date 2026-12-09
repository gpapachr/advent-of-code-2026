package aoc.day07;

import aoc.core.Input;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class Day07Test {

    private static final Input EXAMPLE = Input.of("""
            A is at 10606,13707
            B is +17,-161 from A
            C is -91,+60 from D
            E is at 10379,13888
            G is +0,-0 from H
            SHOVEL is between F and C
            F is at 9960,13817
            D is between E and B
            """);

    private static final String EXPECTED_1 = "10185,13797";

    private final Day07 day = new Day07();

    @Test
    void part1Example() {
        assertEquals(EXPECTED_1, String.valueOf(day.part1(EXAMPLE)));
    }

    @Test
    void part1RulesFromThePuzzleText() {
        // "if X were at 123,456, then Y would be at 121,464 ... Z would be at 122,460"
        assertEquals("122,460", String.valueOf(day.part1(Input.of("""
                SHOVEL is between X and Y
                Y is -2,+8 from X
                X is at 123,456
                """))));
    }

    @Test
    void part2SolvesTheExampleShovelToo() {
        assertEquals(EXPECTED_1, Day07.solveFor("SHOVEL", Day07.parse(EXAMPLE)).toString());
    }

    @Test
    void part2ReadsInstructionsBackwards() {
        // B = C + 2 = 2.  B is halfway between A and C, so A = 2·B − C = 4.  X = A + 1 = 5.
        assertEquals("5,5", Day07.solveFor("X", Day07.parse(Input.of("""
                X is +1,+1 from A
                B is between A and C
                B is +2,+2 from C
                C is at 0,0
                """))).toString());
    }

    @Test
    void part2UnknownsCancelOut() {
        // X and N are both halfway between H and S, so X = N, even though H and S stay unknown.
        assertEquals("4,6", Day07.solveFor("X", Day07.parse(Input.of("""
                X is between H and S
                N is between S and H
                N is at 4,6
                """))).toString());
    }

    @Test
    void part2SaysSoWhenXIsNotPinnedDown() {
        assertThrows(IllegalStateException.class, () -> Day07.solveFor("X", Day07.parse(Input.of("""
                X is between A and B
                A is at 0,0
                """))));
    }
}
