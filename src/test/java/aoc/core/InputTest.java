package aoc.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class InputTest {

    @Test
    void stripsTrailingNewlinesAndSplitsLines() {
        Input input = Input.of("a\nb\r\nc\n\n");
        assertEquals(List.of("a", "b", "c"), input.lines());
    }

    @Test
    void splitsBlocksOnBlankLines() {
        Input input = Input.of("1\n2\n\n3\n\n4\n5\n");
        List<Input> blocks = input.blocks();
        assertEquals(3, blocks.size());
        assertEquals(List.of("4", "5"), blocks.get(2).lines());
    }

    @Test
    void extractsNumbersIncludingNegatives() {
        assertArrayEquals(new long[]{3, -4, 12345678901L}, Input.of("x=3, y=-4: 12345678901").numbers());
    }

    @Test
    void buildsGrid() {
        char[][] grid = Input.of("#.\n.#").grid();
        assertEquals('#', grid[1][1]);
        assertEquals('.', grid[0][1]);
    }
}
