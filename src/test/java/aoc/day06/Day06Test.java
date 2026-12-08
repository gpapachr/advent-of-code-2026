package aoc.day06;

import aoc.core.Input;
import aoc.core.Point;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day06Test {

    // 4--9--2
    // |  |  |
    // 1--6--5
    // |  |  |
    // 3--8--7
    private static final Input EXAMPLE = Input.of("""
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
            """);

    private static final String EXPECTED_1 = "6";

    private final Day06 day = new Day06();

    @Test
    void part1Example() {
        assertEquals(EXPECTED_1, String.valueOf(day.part1(EXAMPLE)));
    }

    @Test
    void wiresAreRecordedBothWays() {
        var wires = Day06.parseWires(EXAMPLE);
        // 4 has no line of its own; it only appears in the lines of 1 and 9.
        assertEquals(Set.of(1, 9), wires.get(4));
        assertEquals(Set.of(9, 1, 8, 5), wires.get(6));
    }

    @Test
    void part2Example() {
        var pins = Map.of(1, new Point(11, 20), 2, new Point(10, 22), 3, new Point(12, 20));
        assertEquals(new Point(12, 22), Day06.place(Day06.parseWires(EXAMPLE), pins, 7));
    }

    @Test
    void part2FindsATurnedGrid() {
        // The picture turned 90 degrees clockwise, then moved by (100, 100):
        // 3--1--4
        // |  |  |
        // 8--6--9
        // |  |  |
        // 7--5--2
        var pins = Map.of(1, new Point(100, 101), 2, new Point(102, 102), 3, new Point(100, 100));
        assertEquals(new Point(102, 100), Day06.place(Day06.parseWires(EXAMPLE), pins, 7));
    }

    @Test
    void part2FindsAFlippedGrid() {
        // The picture flipped left to right, then moved by (5, 5):
        // 2--9--4
        // |  |  |
        // 5--6--1
        // |  |  |
        // 7--8--3
        var pins = Map.of(1, new Point(6, 7), 2, new Point(5, 5), 3, new Point(7, 7));
        assertEquals(new Point(7, 5), Day06.place(Day06.parseWires(EXAMPLE), pins, 7));
    }

    @Test
    void drawingPutsWiredLightsOneStepApart() {
        var wires = Day06.parseWires(EXAMPLE);
        var drawing = Day06.drawGrid(wires);
        wires.forEach((light, neighbours) -> neighbours.forEach(neighbour ->
                assertEquals(1, drawing.get(light).manhattan(drawing.get(neighbour)))));
    }
}
