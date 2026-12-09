package aoc.day09;

import aoc.core.Input;
import aoc.core.Point;
import aoc.core.Solution;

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
     *   <li>Each damaged trace could be any of the 6 shapes; each intact trace is its own shape.</li>
     *   <li>Check a tile against its 4 neighbours. For each direction, ask whether the neighbour
     *       <em>can</em> connect back and whether it <em>can</em> not connect back. A shape of this
     *       tile that connects that way needs the first; one that doesn't connect needs the second.
     *       Shapes with no such support are dropped.</li>
     *   <li>If a tile lost shapes, its neighbours may be able to lose some too: queue them.</li>
     *   <li>Repeat until the queue is empty. A tile left with one shape is deduced.</li>
     * </ol>
     *
     * <p>A tile can lose at most 6 shapes, and every loss re-checks 4 neighbours, so this is
     * O(tiles) time and space.
     */
    static Board deduce(char[][] grid) {
        Board board = startingShapes(grid);
        if (!propagate(board, allTiles(board))) {
            throw new IllegalStateException("The board doesn't support a single circuit");
        }
        return board;
    }

    /** Before any reasoning: a damaged trace could be any shape, an intact one only its own. */
    static Board startingShapes(char[][] grid) {
        return Board.of(grid);
    }

    /**
     * Steps 2–4 above, starting from the tiles in {@code start} (-1 and obstructions are
     * skipped). Narrows {@code board} in place.
     *
     * @return false if some tile is left with no shape at all (a contradiction)
     */
    static boolean propagate(Board board, int[] start) {
        // Tiles to (re)check, kept as a stack in an array, and which tiles are waiting in it so
        // none is added twice. The order doesn't matter: the reasoning ends in the same place.
        int[] toCheck = new int[board.possible.length];
        boolean[] waiting = new boolean[board.possible.length];
        int size = 0;
        for (int tile : start) {
            if (tile >= 0 && board.isTrace[tile] && !waiting[tile]) {
                waiting[tile] = true;
                toCheck[size++] = tile;
            }
        }

        while (size > 0) {
            int tile = toCheck[--size];
            waiting[tile] = false;

            int shapes = board.possible[tile];
            for (int d = 0; d < 4; d++) {
                int neighbour = board.neighbour(tile, d);
                int back = Board.opposite(d);
                boolean isTrace = neighbour >= 0 && board.isTrace[neighbour];
                boolean neighbourCanConnect = isTrace && (board.possible[neighbour] & Board.CONNECTS[back]) != 0;
                boolean neighbourCanRefuse = !isTrace || (board.possible[neighbour] & ~Board.CONNECTS[back]) != 0;

                if (!neighbourCanConnect) {
                    shapes &= ~Board.CONNECTS[d]; // drop the shapes that point this way
                }
                if (!neighbourCanRefuse) {
                    shapes &= Board.CONNECTS[d];  // keep only the shapes that point this way
                }
            }

            if (shapes == 0) {
                return false; // no shape fits this tile
            }
            if (shapes != board.possible[tile]) {
                board.possible[tile] = shapes;
                for (int d = 0; d < 4; d++) {
                    int neighbour = board.neighbour(tile, d);
                    if (neighbour >= 0 && board.isTrace[neighbour] && !waiting[neighbour]) {
                        waiting[neighbour] = true;
                        toCheck[size++] = neighbour;
                    }
                }
            }
        }
        return true;
    }

    private static int[] allTiles(Board board) {
        int[] tiles = new int[board.possible.length];
        for (int i = 0; i < tiles.length; i++) {
            tiles[i] = i;
        }
        return tiles;
    }

    private static int[] neighboursOf(Board board, int tile) {
        int[] neighbours = new int[4];
        for (int d = 0; d < 4; d++) {
            neighbours[d] = board.neighbour(tile, d);
        }
        return neighbours;
    }

    /**
     * The print time of every trace whose shape is known: base cost × position factor,
     * where the factor is 1 + row + 1000 × column (counting from 0).
     */
    static long printTime(Board board) {
        long total = 0;
        for (int tile = 0; tile < board.possible.length; tile++) {
            if (board.isTrace[tile] && board.isDecided(tile)) {
                total += board.shapeAt(tile).cost * positionFactor(new Point(tile / board.cols, tile % board.cols));
            }
        }
        return total;
    }

    static long positionFactor(Point tile) {
        return 1 + tile.row() + 1000L * tile.col();
    }

    /** The board drawn back as text: known shapes, {@code .} for undecided, {@code #} for obstructions. */
    static String draw(Board board) {
        StringBuilder text = new StringBuilder();
        for (int tile = 0; tile < board.possible.length; tile++) {
            if (!board.isTrace[tile]) {
                text.append('#');
            } else if (board.isDecided(tile)) {
                text.append(board.shapeAt(tile).symbol);
            } else {
                text.append('.');
            }
            if (tile % board.cols == board.cols - 1) {
                text.append('\n');
            }
        }
        return text.toString();
    }

    // ---------------------------------------------------------------- Part 2

    /** Every damaged trace repaired so that all traces form one single closed loop. */
    @Override
    public Object part2(Input input) {
        Board repaired = repair(input.grid());
        if (repaired == null) {
            throw new IllegalStateException("No way to repair the board into one single loop");
        }
        return printTime(repaired);
    }

    /** Part 1's deductions, then guessing for whatever is left. Null if it can't be done. */
    static Board repair(char[][] grid) {
        Board board = startingShapes(grid);
        if (!propagate(board, allTiles(board)) || hasSmallLoop(board)) {
            return null;
        }
        return solve(board);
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
     * @param board a board already narrowed down as far as reasoning goes, with no small loop
     * @return the finished board, or null if no guesses from here lead to one single loop
     */
    static Board solve(Board board) {
        int guessTile = -1;
        for (int tile = 0; tile < board.possible.length; tile++) {
            int left = Integer.bitCount(board.possible[tile]);
            if (left > 1 && (guessTile < 0 || left < Integer.bitCount(board.possible[guessTile]))) {
                guessTile = tile;
            }
        }
        if (guessTile < 0) {
            // Everything is decided, and hasSmallLoop already ruled out separate loops: one loop.
            return board;
        }

        for (Shape guess : Shape.values()) {
            if ((board.possible[guessTile] & Board.bit(guess)) == 0) {
                continue; // already ruled out
            }
            Board copy = board.copy();
            copy.possible[guessTile] = Board.bit(guess);
            if (propagate(copy, neighboursOf(copy, guessTile)) && !hasSmallLoop(copy)) {
                Board result = solve(copy);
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
    static boolean hasSmallLoop(Board board) {
        boolean[] seen = new boolean[board.possible.length];
        for (int start = 0; start < board.possible.length; start++) {
            if (!board.isTrace[start] || seen[start] || !board.isDecided(start)) {
                continue;
            }
            int current = start;
            int cameFrom = -1; // the direction back to the tile we came from
            int length = 0;
            while (current >= 0 && !seen[current] && board.isDecided(current)) {
                seen[current] = true;
                length++;

                int d = 0;
                while ((board.possible[current] & Board.CONNECTS[d]) == 0 || d == cameFrom) {
                    d++; // the way the shape points, other than the way we came from
                }
                current = board.neighbour(current, d);
                cameFrom = Board.opposite(d);

                if (current == start) {
                    return length < board.traceCount; // closed: small unless it's every trace
                }
            }
        }
        return false;
    }
}
