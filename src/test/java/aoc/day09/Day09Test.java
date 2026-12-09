package aoc.day09;

import aoc.core.Input;
import aoc.core.Point;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Day09Test {

    private static final Input EXAMPLE = Input.of("""
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
            """);

    private static final Input SMALL = Input.of("""
            F-7
            |#|
            L-J
            """);

    private static final Input LARGE = Input.of("""
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
            """);

    private static final String EXPECTED_1 = "290521";

    private final Day09 day = new Day09();

    @Test
    void part1Example() {
        assertEquals(EXPECTED_1, String.valueOf(day.part1(EXAMPLE)));
    }

    @Test
    void part1SmallAndLargeExamples() {
        assertEquals("50104", String.valueOf(day.part1(SMALL)));
        assertEquals("1853455", String.valueOf(day.part1(LARGE)));
    }

    @Test
    void deducesTheSameBoardAsThePuzzle() {
        char[][] grid = EXAMPLE.grid();
        assertEquals("""
                F-7#F7
                L.....
                F..JF.
                L..7..
                F.....
                L-J#LJ
                """, Day09.draw(grid, Day09.deduce(grid)));
    }

    @Test
    void deducesTheSameLargeBoardAsThePuzzle() {
        char[][] grid = LARGE.grid();
        assertEquals("""
                F7F-.....7
                |||F..|L..
                ..||FJL-..
                ...LJF-..J
                L..7#L..-7
                F..JF-.F7|
                |F7#L..|||
                |||F...JLJ
                ||||..---7
                LJLJL----J
                """, Day09.draw(grid, Day09.deduce(grid)));
    }

    @Test
    void positionFactorFromThePuzzleText() {
        // Bottom-right of a board 26 tiles tall and 3 wide: 1 + 25 + 2000 = 2026; a J there costs 26338.
        assertEquals(2026, Day09.positionFactor(new Point(25, 2)));
        assertEquals(26338, Shape.J.cost * Day09.positionFactor(new Point(25, 2)));
    }

    @Test
    void part2Example() {
        assertEquals("662985", String.valueOf(day.part2(EXAMPLE)));
    }

    @Test
    void part2LargeExample() {
        assertEquals("2663193", String.valueOf(day.part2(LARGE)));
    }

    @Test
    void repairsTheSameBoardAsThePuzzle() {
        char[][] grid = EXAMPLE.grid();
        assertEquals("""
                F-7#F7
                L7|FJ|
                FJLJFJ
                L7F7L7
                FJ|L7|
                L-J#LJ
                """, Day09.draw(grid, Day09.repair(grid)));
    }

    @Test
    void repairsTheSameLargeBoardAsThePuzzle() {
        char[][] grid = LARGE.grid();
        assertEquals("""
                F7F-7F7F-7
                |||FJ||L7|
                ||||FJL-J|
                |LJLJF---J
                L--7#L---7
                F--JF-7F7|
                |F7#L7||||
                |||F7|LJLJ
                |||||L---7
                LJLJL----J
                """, Day09.draw(grid, Day09.repair(grid)));
    }

    @Test
    void oneLoopVersusTwoSeparateLoops() {
        char[][] one = Input.of("""
                F--7
                L--J
                """).grid();
        char[][] two = Input.of("""
                F7F7
                LJLJ
                """).grid();
        assertFalse(Day09.hasSmallLoop(Day09.deduce(one)));
        assertTrue(Day09.hasSmallLoop(Day09.deduce(two)));
    }

    @Test
    void smallLoopIsRejectedEarly() {
        // Left: a closed loop of 4 while the right half is still undecided. It can never become one loop.
        char[][] small = Input.of("""
                F7..
                LJ..
                """).grid();
        assertTrue(Day09.hasSmallLoop(Day09.startingShapes(small)));

        // A chain that still ends in undecided traces is fine: it can keep growing.
        char[][] open = Input.of("""
                F--7
                ....
                """).grid();
        assertFalse(Day09.hasSmallLoop(Day09.startingShapes(open)));

        // A closed loop through every trace is the answer, not a small loop.
        char[][] whole = Input.of("""
                F--7
                L--J
                """).grid();
        assertFalse(Day09.hasSmallLoop(Day09.startingShapes(whole)));
    }
}
