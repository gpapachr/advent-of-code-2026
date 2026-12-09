package aoc.day07;

import aoc.core.Input;
import aoc.core.Solution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * https://adventofcode.com/2026/day/7
 *
 * <p>Each instruction places one location: at fixed coordinates, at an offset from another
 * location, or halfway between two others. Instructions come in any order, and some can't be
 * worked out at all (they need a location nothing defines).
 */
public class Day07 implements Solution {

    /** Coordinates on the map. */
    record Position(long x, long y) {
        @Override
        public String toString() {
            return x + "," + y;
        }
    }

    /**
     * One line of the input.
     *
     * @param name  the location it places
     * @param type  "at", "from" or "between"
     * @param x     for "at" the x coordinate, for "from" the x offset, unused for "between"
     * @param y     the same for y
     * @param needs the locations it needs: none ("at"), one ("from") or two ("between")
     */
    record Instruction(String name, String type, long x, long y, List<String> needs) {
    }

    private static final Pattern AT = Pattern.compile("(\\w+) is at (-?\\d+),(-?\\d+)");
    private static final Pattern FROM = Pattern.compile("(\\w+) is ([+-]?\\d+),([+-]?\\d+) from (\\w+)");
    private static final Pattern BETWEEN = Pattern.compile("(\\w+) is between (\\w+) and (\\w+)");

    // ---------------------------------------------------------------- Part 1

    /**
     * Follows the instructions until the SHOVEL is found.
     *
     * <p>Go through the whole list again and again. Each time, work out every instruction whose
     * needed locations are all known already. Stop when the SHOVEL is known, or when a whole
     * pass finds nothing new (then the SHOVEL can't be found).
     */
    @Override
    public Object part1(Input input) {
        List<Instruction> instructions = parse(input);
        Map<String, Position> known = new HashMap<>();

        boolean foundSomethingNew = true;
        while (foundSomethingNew && !known.containsKey("SHOVEL")) {
            foundSomethingNew = false;
            for (Instruction instruction : instructions) {
                if (!known.containsKey(instruction.name()) && allKnown(instruction.needs(), known)) {
                    known.put(instruction.name(), workOut(instruction, known));
                    foundSomethingNew = true;
                }
            }
        }

        if (!known.containsKey("SHOVEL")) {
            throw new IllegalStateException("The SHOVEL can't be found by following the instructions");
        }
        return known.get("SHOVEL").toString();
    }

    private static boolean allKnown(List<String> names, Map<String, Position> known) {
        for (String name : names) {
            if (!known.containsKey(name)) {
                return false;
            }
        }
        return true;
    }

    /** The position an instruction gives, once every location it needs is known. */
    static Position workOut(Instruction instruction, Map<String, Position> known) {
        if (instruction.type().equals("at")) {
            return new Position(instruction.x(), instruction.y());
        }
        if (instruction.type().equals("from")) {
            Position start = known.get(instruction.needs().getFirst());
            return new Position(start.x() + instruction.x(), start.y() + instruction.y());
        }
        // "between": the average of the two
        Position a = known.get(instruction.needs().get(0));
        Position b = known.get(instruction.needs().get(1));
        return new Position((a.x() + b.x()) / 2, (a.y() + b.y()) / 2);
    }

    // ---------------------------------------------------------------- Part 2

    /**
     * Where the X is. Following the instructions forwards isn't enough here, so every
     * instruction becomes an equation and they're all solved together.
     */
    @Override
    public Object part2(Input input) {
        return solveFor("X", parse(input)).toString();
    }

    /**
     * Solves all the instructions as equations together (the school method for simultaneous
     * equations, also called Gaussian elimination) and returns where {@code target} is.
     *
     * <p>We keep the equations we've already "solved for" a name: that name has a 1 in front
     * and appears in no other solved equation. Each new equation goes through three steps:
     * <ol>
     *   <li><b>Substitute:</b> every name in it that already has a solved equation is replaced
     *       using that equation, so it disappears.</li>
     *   <li><b>Pick</b> one of the names left and divide so it has a 1 in front. Don't pick the
     *       target while there's another name to pick: the target should end up alone.</li>
     *   <li><b>Clean up:</b> remove the picked name from all the older solved equations.</li>
     * </ol>
     * At the end, the target is found if its equation is just {@code 1·target = (x, y)}.
     */
    static Position solveFor(String target, List<Instruction> instructions) {
        Map<String, Equation> solved = new HashMap<>(); // name → the equation solved for it

        for (Instruction instruction : instructions) {
            Equation equation = new Equation(instruction);

            // Step 1: substitute.
            for (String name : List.copyOf(equation.names())) {
                if (solved.containsKey(name)) {
                    equation.subtract(solved.get(name), equation.numberInFrontOf(name));
                }
            }
            if (equation.names().isEmpty()) {
                continue; // nothing new: everything in it was already known
            }

            // Step 2: pick a name (the target only if it's the only one left).
            String picked = target;
            for (String name : equation.names()) {
                if (!name.equals(target)) {
                    picked = name;
                    break;
                }
            }
            equation.divideBy(equation.numberInFrontOf(picked));

            // Step 3: clean up the older solved equations.
            for (Equation older : solved.values()) {
                Fraction amount = older.numberInFrontOf(picked);
                if (!amount.isZero()) {
                    older.subtract(equation, amount);
                }
            }
            solved.put(picked, equation);
        }

        Equation answer = solved.get(target);
        if (answer == null || answer.names().size() != 1) {
            throw new IllegalStateException("The instructions don't pin down " + target);
        }
        return new Position(answer.rightX().toLong(), answer.rightY().toLong());
    }

    /** One Instruction per line. Long.parseLong accepts a leading "+", so "+17" works. */
    static List<Instruction> parse(Input input) {
        List<Instruction> instructions = new ArrayList<>();
        for (String line : input.lines()) {
            Matcher m;
            if ((m = AT.matcher(line)).matches()) {
                instructions.add(new Instruction(m.group(1), "at",
                        Long.parseLong(m.group(2)), Long.parseLong(m.group(3)), List.of()));
            } else if ((m = FROM.matcher(line)).matches()) {
                instructions.add(new Instruction(m.group(1), "from",
                        Long.parseLong(m.group(2)), Long.parseLong(m.group(3)), List.of(m.group(4))));
            } else if ((m = BETWEEN.matcher(line)).matches()) {
                instructions.add(new Instruction(m.group(1), "between",
                        0, 0, List.of(m.group(2), m.group(3))));
            } else {
                throw new IllegalArgumentException("Unrecognised line: " + line);
            }
        }
        return instructions;
    }
}
