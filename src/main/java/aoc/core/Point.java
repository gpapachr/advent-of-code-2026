package aoc.core;

import java.util.List;

/**
 * A position on a grid, or a step between positions.
 *
 * <p>Uses the same layout as {@link Input#grid()}: {@code row} is the line number and grows
 * downwards, {@code col} is the character within the line and grows to the right. So
 * {@code new Point(0, 0)} is the top-left corner and {@code grid[row][col]} is the character there.
 *
 * <p>The same type serves as a direction: {@link #UP} is just the step {@code (-1, 0)},
 * and moving is {@code position.plus(direction)}.
 */
public record Point(int row, int col) {

    /** One step towards the top of the grid (the previous line). */
    public static final Point UP = new Point(-1, 0);
    /** One step towards the bottom of the grid (the next line). */
    public static final Point DOWN = new Point(1, 0);
    /** One step towards the start of the line. */
    public static final Point LEFT = new Point(0, -1);
    /** One step towards the end of the line. */
    public static final Point RIGHT = new Point(0, 1);

    /**
     * The four straight directions in clockwise order: up, right, down, left.
     * Because of the order, the next index is a right turn and the previous one a left turn:
     * {@code DIRECTIONS_4.get((i + 1) % 4)} turns right, {@code (i + 3) % 4} turns left.
     */
    public static final List<Point> DIRECTIONS_4 = List.of(UP, RIGHT, DOWN, LEFT);

    /**
     * All eight directions, straight and diagonal, in clockwise order starting from up:
     * up, up-right, right, down-right, down, down-left, left, up-left.
     * Turning by 45 degrees is a step of one index, by 90 degrees two.
     */
    public static final List<Point> DIRECTIONS_8 = List.of(
            UP, new Point(-1, 1), RIGHT, new Point(1, 1),
            DOWN, new Point(1, -1), LEFT, new Point(-1, -1));

    /**
     * Adds the rows and columns of the two points.
     * Mostly used to move: {@code position.plus(Point.RIGHT)} is the cell to the right.
     */
    public Point plus(Point other) {
        return new Point(row + other.row, col + other.col);
    }

    /**
     * Multiplies both row and column by {@code factor}.
     * Used to scale a direction: {@code position.plus(Point.DOWN.times(3))} is three cells down.
     */
    public Point times(int factor) {
        return new Point(row * factor, col * factor);
    }

    /**
     * The four cells that share a side with this one (up, right, down, left).
     * They may lie outside the grid: filter them with {@link #inBounds(char[][])}.
     */
    public List<Point> neighbours4() {
        return DIRECTIONS_4.stream().map(this::plus).toList();
    }

    /**
     * The eight cells that touch this one, diagonals included.
     * They may lie outside the grid: filter them with {@link #inBounds(char[][])}.
     */
    public List<Point> neighbours8() {
        return DIRECTIONS_8.stream().map(this::plus).toList();
    }

    /**
     * Manhattan (taxicab) distance: how many up/down/left/right steps it takes to
     * get from this point to {@code other} on an open grid, ignoring walls.
     */
    public int manhattan(Point other) {
        return Math.abs(row - other.row) + Math.abs(col - other.col);
    }

    /**
     * Whether this point lies inside the grid, so that {@link #at(char[][])} is safe to call.
     * Checks the length of this point's own row, so lines of different lengths work too.
     */
    public boolean inBounds(char[][] grid) {
        return row >= 0 && row < grid.length && col >= 0 && col < grid[row].length;
    }

    /**
     * The character of the grid at this point, i.e. {@code grid[row][col]}.
     * Throws ArrayIndexOutOfBoundsException if the point is outside: check {@link #inBounds(char[][])} first.
     */
    public char at(char[][] grid) {
        return grid[row][col];
    }
}
