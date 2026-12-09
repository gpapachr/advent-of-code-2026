package aoc.day09;

import aoc.core.Point;

/**
 * The mainboard stored in plain arrays, so it's fast to read and cheap to copy.
 *
 * <p>Tile (row, col) lives at index {@code row * cols + col}. For every tile,
 * {@code possible[index]} is a <b>bit mask</b> of the shapes it could still be: bit {@code i}
 * is set when {@code Shape.values()[i]} is still possible. For example {@code 0b000011} means
 * "{@code |} or {@code -}". This is the same as an {@code EnumSet<Shape>}, but a whole board of
 * them is one {@code int[]}, and copying it is a single {@code clone()}.
 */
final class Board {

    /** The 4 directions, numbered 0–3 in this order. The opposite of d is {@code (d + 2) % 4}. */
    static final Point[] DIRECTIONS = {Point.UP, Point.RIGHT, Point.DOWN, Point.LEFT};

    /** ALL_SHAPES has every shape's bit set: what a damaged trace starts as. */
    static final int ALL_SHAPES = (1 << Shape.values().length) - 1;

    /** CONNECTS[d] has the bit set of every shape that connects towards direction d. */
    static final int[] CONNECTS = new int[4];

    static {
        for (int d = 0; d < 4; d++) {
            for (Shape shape : Shape.values()) {
                if (shape.connects(DIRECTIONS[d])) {
                    CONNECTS[d] |= bit(shape);
                }
            }
        }
    }

    final int rows;
    final int cols;
    /** False for obstructions. Never changes, so copies share it. */
    final boolean[] isTrace;
    /** How many tiles are traces. */
    final int traceCount;
    /** The shapes every tile could still be (0 for obstructions). */
    final int[] possible;

    private Board(int rows, int cols, boolean[] isTrace, int traceCount, int[] possible) {
        this.rows = rows;
        this.cols = cols;
        this.isTrace = isTrace;
        this.traceCount = traceCount;
        this.possible = possible;
    }

    /** Before any reasoning: a damaged trace could be any shape, an intact one only its own. */
    static Board of(char[][] grid) {
        int rows = grid.length;
        int cols = grid[0].length;
        boolean[] isTrace = new boolean[rows * cols];
        int[] possible = new int[rows * cols];
        int traceCount = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                char tile = grid[row][col];
                if (tile == '#') {
                    continue;
                }
                int index = row * cols + col;
                isTrace[index] = true;
                possible[index] = tile == '.' ? ALL_SHAPES : bit(Shape.of(tile));
                traceCount++;
            }
        }
        return new Board(rows, cols, isTrace, traceCount, possible);
    }

    /** A copy to make guesses on. Only the shapes are copied; the rest never changes. */
    Board copy() {
        return new Board(rows, cols, isTrace, traceCount, possible.clone());
    }

    /** The index of the tile one step from {@code index} towards direction d, or -1 if off the board. */
    int neighbour(int index, int d) {
        int row = index / cols + DIRECTIONS[d].row();
        int col = index % cols + DIRECTIONS[d].col();
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            return -1;
        }
        return row * cols + col;
    }

    /** Is this trace down to exactly one shape? */
    boolean isDecided(int index) {
        return Integer.bitCount(possible[index]) == 1;
    }

    /** The one shape of a decided trace. */
    Shape shapeAt(int index) {
        return Shape.values()[Integer.numberOfTrailingZeros(possible[index])];
    }

    static int bit(Shape shape) {
        return 1 << shape.ordinal();
    }

    static int opposite(int d) {
        return (d + 2) % 4;
    }
}
