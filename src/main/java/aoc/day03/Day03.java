package aoc.day03;

import aoc.core.Input;
import aoc.core.Point;
import aoc.core.Solution;

import java.util.HashSet;
import java.util.Set;

/** https://adventofcode.com/2026/day/3 */
public class Day03 implements Solution {
    private final static char TREE = '#';

    @Override
    public Object part1(Input input) {
        char[][] grid = input.grid();
        long count = 0;
        for (int r1 = 0; r1 < grid.length; r1++) {
            for (int r2 = r1 + 1; r2 < grid.length; r2++) {
                count += squaresForRowPair(grid, r1, r2);
            }
        }
        return count;
    }

    private long squaresForRowPair(char[][] grid, int r1, int r2) {
        int gap = r2 - r1;
        int cols = Math.min(grid[r1].length, grid[r2].length);
        long count = 0;
        for (int c1 = 0; c1 + gap < cols; c1++) {
            if (hasCorners(grid, r1, r2, c1, c1 + gap)) {
                count++;
            }
        }
        return count;
    }

    private boolean hasCorners(char[][] grid, int r1, int r2, int c1, int c2) {
        return grid[r1][c1] == TREE && grid[r2][c1] == TREE && grid[r1][c2] == TREE && grid[r2][c2] == TREE;
    }

    @Override
    public Object part2(Input input) {
        Set<Point> trees = treePoints(input.grid());
        long directedSides = 0;
        for (Point p : trees) {
            for (Point q : trees) {
                if (!p.equals(q) && isSquareSide(p, q, trees)) {
                    directedSides++;
                }
            }
        }
        return directedSides / 4;
    }

    private Set<Point> treePoints(char[][] grid) {
        Set<Point> points = new HashSet<>();
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                if (grid[row][col] == TREE) {
                    points.add(new Point(row, col));
                }
            }
        }
        return points;
    }

    /** Rotates the side p->q a quarter turn to find where the square's other two corners must be. */
    private boolean isSquareSide(Point p, Point q, Set<Point> trees) {
        int dr = q.row() - p.row();
        int dc = q.col() - p.col();
        Point r = new Point(q.row() + dc, q.col() - dr);
        Point s = new Point(p.row() + dc, p.col() - dr);
        return trees.contains(r) && trees.contains(s);
    }
}
