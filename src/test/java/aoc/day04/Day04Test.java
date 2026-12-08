package aoc.day04;

import aoc.core.Input;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day04Test {

    private static final Input EXAMPLE = Input.of("""
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???
            """);

    private static final Input EXAMPLE_2 = Input.of("""
            rro??
            ?g
            ?g???
            ??r?????
            ??g?
            ??
            yy?v?o
            ???v
            b?g??
            ?y??v?or
            ????r?o
            ??
            ?????
            ?r??v?r
            """);

    private static final String EXPECTED_1 = "16";

    private final Day04 day = new Day04();

    @Test
    void part1Example() {
        assertEquals(EXPECTED_1, String.valueOf(day.part1(EXAMPLE)));
    }

    @Test
    void eachExampleBarcode() {
        assertEquals(3, Day04.fewestInstructions("rgbrgbrgbr"));
        assertEquals(2, Day04.fewestInstructions("?rv"));
        assertEquals(5, Day04.fewestInstructions("o??v???y"));
        assertEquals(4, Day04.fewestInstructions("??bg?v??"));
        assertEquals(1, Day04.fewestInstructions("??b?????"));
        assertEquals(1, Day04.fewestInstructions("???"));
    }

    @Test
    void part2Example() {
        assertEquals("16", String.valueOf(day.part2(EXAMPLE_2)));
    }

    @Test
    void part2ExampleSolutionFromThePuzzleFits() {
        String joined = "rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r";
        assertEquals(true, Day04.canPrint(joined, 16));
        assertEquals(false, Day04.canPrint(joined, 15));
    }
}
