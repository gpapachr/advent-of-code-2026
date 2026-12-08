package aoc.day06;

import aoc.core.Bfs;
import aoc.core.Input;
import aoc.core.Point;
import aoc.core.Solution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * https://adventofcode.com/2026/day/6
 *
 * <p>The lights form a square grid, each wired to the lights above, below, left and right.
 * The IDs say nothing about positions, so the layout has to be worked out from the wires.
 */
public class Day06 implements Solution {

    /**
     * The light in the middle of the grid: the only one that is the same number of steps
     * away from all four corners.
     */
    @Override
    public Object part1(Input input) {
        Map<Integer, Set<Integer>> wires = parseWires(input);

        // 1. Find the four corners.
        List<Integer> corners = findCorners(wires);

        // 2. From each corner, the fewest steps to every light.
        List<Map<Integer, Integer>> stepsFromCorner = new ArrayList<>();
        for (int corner : corners) {
            stepsFromCorner.add(Bfs.distancesFrom(corner, wires::get));
        }

        // 3. The middle is the light that is equally far from every corner.
        for (int light : wires.keySet()) {
            if (sameDistanceFromAll(light, stepsFromCorner)) {
                return light;
            }
        }
        throw new IllegalStateException("No light is equally far from all four corners");
    }

    private static boolean sameDistanceFromAll(int light, List<Map<Integer, Integer>> stepsFromCorner) {
        int first = stepsFromCorner.getFirst().get(light);
        for (Map<Integer, Integer> steps : stepsFromCorner) {
            if (steps.get(light) != first) {
                return false;
            }
        }
        return true;
    }

    /** The corners are the only lights with just 2 wires (edges have 3, the inside 4). */
    static List<Integer> findCorners(Map<Integer, Set<Integer>> wires) {
        List<Integer> corners = new ArrayList<>();
        for (int light : wires.keySet()) {
            if (wires.get(light).size() == 2) {
                corners.add(light);
            }
        }
        return corners;
    }

    /**
     * Each light and the lights it's wired to. A line like {@code 5-7,6,2} is light 5 wired to
     * 7, 6 and 2. Wires work both ways, so each one is recorded on both lights: some lights
     * have no line of their own and only appear in other lights' lists.
     */
    static Map<Integer, Set<Integer>> parseWires(Input input) {
        Map<Integer, Set<Integer>> wires = new HashMap<>();
        for (String line : input.lines()) {
            String[] parts = line.split("-");
            int light = Integer.parseInt(parts[0]);
            for (String other : parts[1].split(",")) {
                int neighbour = Integer.parseInt(other);
                wires.computeIfAbsent(light, k -> new HashSet<>()).add(neighbour);
                wires.computeIfAbsent(neighbour, k -> new HashSet<>()).add(light);
            }
        }
        return wires;
    }

    // ---------------------------------------------------------------- Part 2

    /** The three lights the instructions pin to fixed coordinates. */
    private static final Map<Integer, Point> PINS = Map.of(
            1, new Point(47, 30),
            2, new Point(29, 59),
            3, new Point(56, 35));

    /**
     * The 8 ways to lay a square grid down: 4 turns, then the same 4 turns flipped over.
     * Each one says where a position {@code (r, c)} of our drawing goes.
     */
    private static final List<UnaryOperator<Point>> ORIENTATIONS = List.of(
            p -> new Point(p.row(), p.col()),     // as drawn
            p -> new Point(p.col(), -p.row()),    // turned 90 degrees
            p -> new Point(-p.row(), -p.col()),   // turned 180 degrees
            p -> new Point(-p.col(), p.row()),    // turned 270 degrees
            p -> new Point(p.row(), -p.col()),    // flipped
            p -> new Point(-p.col(), -p.row()),   // flipped, turned 90 degrees
            p -> new Point(-p.row(), p.col()),    // flipped, turned 180 degrees
            p -> new Point(p.col(), p.row()));    // flipped, turned 270 degrees

    /** Where light 2026 ends up once the grid is laid so lights 1, 2 and 3 sit on their pins. */
    @Override
    public Object part2(Input input) {
        Point position = place(parseWires(input), PINS, 2026);
        return position.row() + "," + position.col();
    }

    /**
     * Where {@code light} ends up once the grid is turned and slid so that every pinned light
     * sits on its pin. The coordinates are plain pairs: whether the first number is called
     * "x" or "row" doesn't matter, because all 8 orientations are tried.
     */
    static Point place(Map<Integer, Set<Integer>> wires, Map<Integer, Point> pins, int light) {
        // Step 1: our own drawing of the grid, right shape but maybe the wrong way round.
        Map<Integer, Point> drawing = drawGrid(wires);

        // Step 2: try each of the 8 orientations.
        int anchor = pins.keySet().iterator().next(); // any pinned light works for the slide
        for (UnaryOperator<Point> turn : ORIENTATIONS) {
            // Slide so the anchor lands exactly on its pin: slide = pin - turned position.
            Point slide = pins.get(anchor).plus(turn.apply(drawing.get(anchor)).times(-1));

            if (allPinsFit(drawing, pins, turn, slide)) {
                // Step 3: the same turn and slide, applied to the light we're asked about.
                return turn.apply(drawing.get(light)).plus(slide);
            }
        }
        throw new IllegalStateException("No orientation puts every pinned light on its pin");
    }

    /** Does every pinned light land on its pin with this turn and slide? */
    private static boolean allPinsFit(Map<Integer, Point> drawing, Map<Integer, Point> pins,
                                      UnaryOperator<Point> turn, Point slide) {
        for (int pinned : pins.keySet()) {
            Point landsAt = turn.apply(drawing.get(pinned)).plus(slide);
            if (!landsAt.equals(pins.get(pinned))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Gives every light a {@code (row, col)} position in our own drawing of the grid.
     *
     * <p>Call one corner A and put it at {@code (0, 0)}. The corner closest to A is next to it
     * (the opposite one is twice as far); call it B, at {@code (0, side)} where side is the
     * number of steps from A to B. BFS gives every light's steps from A and from B:
     * <pre>
     *   steps from A = row + col
     *   steps from B = row + (side - col)
     * </pre>
     * Two equations, two unknowns, so:
     * <pre>
     *   row = (stepsA + stepsB - side) / 2
     *   col = (stepsA - stepsB + side) / 2
     * </pre>
     */
    static Map<Integer, Point> drawGrid(Map<Integer, Set<Integer>> wires) {
        List<Integer> corners = findCorners(wires);

        int cornerA = corners.getFirst();
        Map<Integer, Integer> stepsFromA = Bfs.distancesFrom(cornerA, wires::get);

        // B: the other corner with the fewest steps from A, so it's next to A, not opposite.
        int cornerB = corners.get(1);
        for (int corner : corners) {
            if (corner != cornerA && stepsFromA.get(corner) < stepsFromA.get(cornerB)) {
                cornerB = corner;
            }
        }
        Map<Integer, Integer> stepsFromB = Bfs.distancesFrom(cornerB, wires::get);
        int side = stepsFromA.get(cornerB);

        Map<Integer, Point> drawing = new HashMap<>();
        for (int light : wires.keySet()) {
            int stepsA = stepsFromA.get(light);
            int stepsB = stepsFromB.get(light);
            drawing.put(light, new Point((stepsA + stepsB - side) / 2, (stepsA - stepsB + side) / 2));
        }
        return drawing;
    }
}
