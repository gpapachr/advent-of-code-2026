package aoc.core;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BfsTest {

    @Test
    void countsFewestStepsInAGraph() {
        // 1 - 2 - 3 - 4, plus a shortcut 1 - 4, and 5 on its own
        Map<Integer, List<Integer>> wires = Map.of(
                1, List.of(2, 4),
                2, List.of(1, 3),
                3, List.of(2, 4),
                4, List.of(3, 1),
                5, List.of());

        Map<Integer, Integer> steps = Bfs.distancesFrom(1, wires::get);

        assertEquals(0, steps.get(1));
        assertEquals(1, steps.get(2));
        assertEquals(1, steps.get(4)); // the shortcut, not 3 steps the long way
        assertEquals(2, steps.get(3));
        assertFalse(steps.containsKey(5)); // unreachable
    }

    @Test
    void walksAroundWallsInAGrid() {
        char[][] grid = Input.of("""
                .#.
                .#.
                ...
                """).grid();

        Map<Point, Integer> steps = Bfs.distancesFrom(new Point(0, 0),
                p -> p.neighbours4().stream().filter(n -> n.inBounds(grid) && n.at(grid) != '#').toList());

        assertEquals(6, steps.get(new Point(0, 2))); // down, down, right, right, up, up
    }
}
