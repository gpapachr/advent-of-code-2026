package aoc.core;

import java.util.List;

/** A grid position. {@code row} grows downwards, {@code col} grows to the right. */
public record Point(int row, int col) {

    public static final Point UP = new Point(-1, 0);
    public static final Point DOWN = new Point(1, 0);
    public static final Point LEFT = new Point(0, -1);
    public static final Point RIGHT = new Point(0, 1);

    /** Up, right, down, left: clockwise order, so index + 1 turns right. */
    public static final List<Point> DIRECTIONS_4 = List.of(UP, RIGHT, DOWN, LEFT);
    public static final List<Point> DIRECTIONS_8 = List.of(
            UP, new Point(-1, 1), RIGHT, new Point(1, 1),
            DOWN, new Point(1, -1), LEFT, new Point(-1, -1));

    public Point plus(Point other) {
        return new Point(row + other.row, col + other.col);
    }

    public Point times(int factor) {
        return new Point(row * factor, col * factor);
    }

    public List<Point> neighbours4() {
        return DIRECTIONS_4.stream().map(this::plus).toList();
    }

    public List<Point> neighbours8() {
        return DIRECTIONS_8.stream().map(this::plus).toList();
    }

    public int manhattan(Point other) {
        return Math.abs(row - other.row) + Math.abs(col - other.col);
    }

    public boolean inBounds(char[][] grid) {
        return row >= 0 && row < grid.length && col >= 0 && col < grid[row].length;
    }

    public char at(char[][] grid) {
        return grid[row][col];
    }
}
