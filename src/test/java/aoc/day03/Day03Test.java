package aoc.day03;

import aoc.core.Input;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day03Test {

    private static final Input EXAMPLE_30 = Input.of("""
            #####
            #####
            #####
            #####
            #####
            """);
    private static final Input EXAMPLE_5 = Input.of("""
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
            """);
    private static final Input EXAMPLE_2 = Input.of("""
            #...#..
            .......
            ..#...#
            .......
            #...#..
            .......
            ..#...#
            """);

    private static final Input EXAMPLE_1 = Input.of("""
            ..#..
            .....
            #...#
            .....
            ..#..
            """);

    private static final Input EXAMPLE_6 = Input.of("""
            #..#..#
            .......
            .......
            #..#..#
            .......
            .......
            #..#..#
            """);

    private static final Input EXAMPLE_196 = Input.of("""
            #######
            #######
            #######
            #######
            #######
            #######
            #######
            """);

    private final Day03 day = new Day03();

    @Test
    void part1ExampleWith30Squares() {
        assertEquals("30", String.valueOf(day.part1(EXAMPLE_30)));
    }

    @Test
    void part1ExampleWith5Squares() {
        assertEquals("5", String.valueOf(day.part1(EXAMPLE_5)));
    }

    @Test
    void part1ExampleWith2Squares() {
        assertEquals("2", String.valueOf(day.part1(EXAMPLE_2)));
    }

    @Test
    void part2ExampleWith1Square() {
        assertEquals("1", String.valueOf(day.part2(EXAMPLE_1)));
    }

    @Test
    void part2ExampleWith6Squares() {
        assertEquals("6", String.valueOf(day.part2(EXAMPLE_6)));
    }

    @Test
    void part2ExampleWith1Squares() {
        assertEquals("196", String.valueOf(day.part2(EXAMPLE_196)));
    }
}
