package aoc.day09;

import aoc.core.Input;
import aoc.core.Point;
import aoc.core.Solution;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * https://adventofcode.com/2026/day/9
 */
public class Day09 implements Solution {

    @Override
    public Object part1(Input input) {
        return printTime(deduce(input.grid()));
    }

    /**
     * Narrows down what every trace could be.
     *
     * <ol>
     *   <li>Each damaged trace could be any of the 6 shapes; each intact trace is its own shape.
     *       Obstructions aren't traces, so they're not in the map.</li>
     *   <li>Check a tile against its 4 neighbours. For each direction, ask whether the neighbour
     *       <em>can</em> connect back and whether it <em>can</em> not connect back. A shape of this
     *       tile that connects that way needs the first; one that doesn't connect needs the second.
     *       Shapes with no such support are dropped.</li>
     *   <li>If a tile lost shapes, its neighbours may be able to lose some too: queue them.</li>
     *   <li>Repeat until the queue is empty. A tile left with one shape is deduced.</li>
     * </ol>
     *
     * <p>A tile can lose at most 6 shapes, and every loss re-checks 4 neighbours of at most
     * 6 shapes each, so this is O(tiles) time and space.
     *
     * @return for every trace tile (not obstructions), the shapes it could still be
     */
    static Map<Point, EnumSet<Shape>> deduce(char[][] grid) {
        Map<Point, EnumSet<Shape>> possible = startingShapes(grid);
        if (!propagate(possible, possible.keySet())) {
            throw new IllegalStateException("The board contradicts itself");
        }
        return possible;
    }

    /** Before any reasoning: a damaged trace could be any shape, an intact one only its own. */
    static Map<Point, EnumSet<Shape>> startingShapes(char[][] grid) {
        Map<Point, EnumSet<Shape>> possible = new HashMap<>();
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                char tile = grid[row][col];
                if (tile == '#') {
                    continue;
                }
                possible.put(new Point(row, col),
                        tile == '.' ? EnumSet.allOf(Shape.class) : EnumSet.of(Shape.of(tile)));
            }
        }
        return possible;
    }

    /**
     * Steps 2–4 above, starting from the tiles in {@code start}. Narrows {@code possible} in place.
     *
     * @return false if some tile is left with no shape at all (a contradiction)
     */
    static boolean propagate(Map<Point, EnumSet<Shape>> possible, Collection<Point> start) {
        // Tiles to (re)check, and the same tiles as a set so none is queued twice.
        // Positions in start that aren't traces (obstructions, off the board) are skipped.
        Queue<Point> toCheck = new ArrayDeque<>();
        Set<Point> queued = new HashSet<>();
        for (Point tile : start) {
            if (possible.containsKey(tile) && queued.add(tile)) {
                toCheck.add(tile);
            }
        }

        while (!toCheck.isEmpty()) {
            Point tile = toCheck.poll();
            queued.remove(tile);
            EnumSet<Shape> shapes = possible.get(tile);

            boolean lostShapes = false;
            for (Point direction : Point.DIRECTIONS_4) {
                Point neighbour = tile.plus(direction);
                Point backTowardsTile = direction.times(-1);
                boolean neighbourCanConnect = canConnect(possible, neighbour, backTowardsTile);
                boolean neighbourCanRefuse = canRefuse(possible, neighbour, backTowardsTile);

                lostShapes |= shapes.removeIf(shape -> shape.connects(direction) ? !neighbourCanConnect : !neighbourCanRefuse);
            }

            if (shapes.isEmpty()) {
                return false; // no shape fits this tile
            }
            if (lostShapes) {
                for (Point neighbour : tile.neighbours4()) {
                    if (possible.containsKey(neighbour) && queued.add(neighbour)) {
                        toCheck.add(neighbour);
                    }
                }
            }
        }
        return true;
    }

    /** Could {@code tile} connect towards {@code direction}? Never if it's an obstruction or off the board. */
    private static boolean canConnect(Map<Point, EnumSet<Shape>> possible, Point tile, Point direction) {
        EnumSet<Shape> shapes = possible.get(tile);
        if (shapes == null) {
            return false;
        }
        for (Shape shape : shapes) {
            if (shape.connects(direction)) {
                return true;
            }
        }
        return false;
    }

    /** Could {@code tile} <em>not</em> connect towards {@code direction}? Always if it's not a trace. */
    private static boolean canRefuse(Map<Point, EnumSet<Shape>> possible, Point tile, Point direction) {
        EnumSet<Shape> shapes = possible.get(tile);
        if (shapes == null) {
            return true;
        }
        for (Shape shape : shapes) {
            if (!shape.connects(direction)) {
                return true;
            }
        }
        return false;
    }

    /**
     * The print time of every trace whose shape is known: base cost × position factor,
     * where the factor is 1 + row + 1000 × column (counting from 0).
     */
    static long printTime(Map<Point, EnumSet<Shape>> possible) {
        long total = 0;
        for (Map.Entry<Point, EnumSet<Shape>> entry : possible.entrySet()) {
            if (entry.getValue().size() == 1) {
                Shape shape = entry.getValue().iterator().next();
                total += shape.cost * positionFactor(entry.getKey());
            }
        }
        return total;
    }

    static long positionFactor(Point tile) {
        return 1 + tile.row() + 1000L * tile.col();
    }

    /** The board drawn back as text: known shapes, {@code .} for undecided, {@code #} for obstructions. */
    static String draw(char[][] grid, Map<Point, EnumSet<Shape>> possible) {
        StringBuilder board = new StringBuilder();
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                EnumSet<Shape> shapes = possible.get(new Point(row, col));
                if (shapes == null) {
                    board.append('#');
                } else if (shapes.size() == 1) {
                    board.append(shapes.iterator().next().symbol);
                } else {
                    board.append('.');
                }
            }
            board.append('\n');
        }
        return board.toString();
    }

    // ---------------------------------------------------------------- Part 2

    /** Every damaged trace repaired so that all traces form one single closed loop. */
    @Override
    public Object part2(Input input) {
        Map<Point, EnumSet<Shape>> repaired = repair(input.grid());
        if (repaired == null) {
            throw new IllegalStateException("No way to repair the board into one single loop");
        }
        return printTime(repaired);
    }

    /** Part 1's deductions, then guessing for whatever is left. Null if it can't be done. */
    static Map<Point, EnumSet<Shape>> repair(char[][] grid) {
        Map<Point, EnumSet<Shape>> possible = startingShapes(grid);
        if (!propagate(possible, possible.keySet()) || hasSmallLoop(possible)) {
            return null;
        }
        return solve(possible);
    }

    /**
     * Guess, deduce, repeat (backtracking), the way people solve a hard Sudoku with a pencil.
     *
     * <ol>
     *   <li>If every tile has exactly one shape: that's the answer. Every board that reaches
     *       here passed {@link #hasSmallLoop}, so it can't be several separate loops.</li>
     *   <li>Otherwise pick the undecided tile with the fewest shapes left (fewest ways to be
     *       wrong) and try each of its shapes in turn:</li>
     *   <li>on a <em>copy</em> of the board, fix the tile to that shape and let part 1's
     *       reasoning fill in everything that forces, starting from the tile's neighbours;</li>
     *   <li>if that doesn't contradict itself and doesn't close a small loop (see
     *       {@link #hasSmallLoop}), repeat all of this on the copy.</li>
     * </ol>
     * A wrong guess is undone simply by throwing its copy away.
     *
     * @param possible a board already narrowed down as far as reasoning goes, with no small loop
     * @return the finished board, or null if no guesses from here lead to one single loop
     */
    static Map<Point, EnumSet<Shape>> solve(Map<Point, EnumSet<Shape>> possible) {
        Point guessTile = null;
        for (Map.Entry<Point, EnumSet<Shape>> entry : possible.entrySet()) {
            int left = entry.getValue().size();
            if (left > 1 && (guessTile == null || left < possible.get(guessTile).size())) {
                guessTile = entry.getKey();
            }
        }
        if (guessTile == null) {
            // Everything is decided, and hasSmallLoop already ruled out separate loops: one loop.
            return possible;
        }

        for (Shape guess : possible.get(guessTile)) {
            Map<Point, EnumSet<Shape>> copy = copyOf(possible);
            copy.put(guessTile, EnumSet.of(guess));
            if (propagate(copy, guessTile.neighbours4()) && !hasSmallLoop(copy)) {
                Map<Point, EnumSet<Shape>> result = solve(copy);
                if (result != null) {
                    return result;
                }
            }
        }
        return null; // no shape works here: a guess made earlier was wrong
    }

    /**
     * Reject early: is there already a closed loop of decided traces that doesn't include every
     * trace? A closed loop can never be opened again, so such a board can never become one
     * single loop, and there's no point guessing any further on it.
     *
     * <p>From every decided trace not seen yet, walk along its connections without turning back:
     * <ul>
     *   <li>reaching an undecided trace: the chain is still open, which is fine;</li>
     *   <li>arriving back at the start: a closed loop. If it's shorter than the number of
     *       traces, it's a small loop.</li>
     * </ul>
     * Every walked trace is marked as seen, so the whole check is O(tiles).
     */
    static boolean hasSmallLoop(Map<Point, EnumSet<Shape>> possible) {
        Set<Point> seen = new HashSet<>();
        for (Point start : possible.keySet()) {
            if (seen.contains(start) || possible.get(start).size() != 1) {
                continue;
            }
            Point previous = null;
            Point current = start;
            int length = 0;
            while (true) {
                EnumSet<Shape> shapes = possible.get(current);
                if (shapes.size() != 1) {
                    break; // reached an undecided trace: the chain is open
                }
                seen.add(current);
                length++;

                Shape shape = shapes.iterator().next();
                Point next = null;
                for (Point direction : Point.DIRECTIONS_4) {
                    Point candidate = current.plus(direction);
                    if (shape.connects(direction) && !candidate.equals(previous)) {
                        next = candidate; // the way we didn't come from
                        break;
                    }
                }
                previous = current;
                current = next;

                if (current.equals(start)) {
                    return length < possible.size(); // closed: small unless it's every trace
                }
            }
        }
        return false;
    }

    private static Map<Point, EnumSet<Shape>> copyOf(Map<Point, EnumSet<Shape>> possible) {
        Map<Point, EnumSet<Shape>> copy = new HashMap<>();
        for (Map.Entry<Point, EnumSet<Shape>> entry : possible.entrySet()) {
            copy.put(entry.getKey(), EnumSet.copyOf(entry.getValue()));
        }
        return copy;
    }
}
