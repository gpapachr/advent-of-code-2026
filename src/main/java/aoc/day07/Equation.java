package aoc.day07;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * One equation: {@code number × name + number × name + ... = right side}.
 *
 * <p>Each instruction is a fact that turns into an equation. x and y follow the same equation,
 * only with different numbers on the right, so one Equation keeps both right sides:
 *
 * <pre>
 *   N is at 5,7              →  1·N               = (5, 7)
 *   N is +3,-2 from B        →  1·N − 1·B         = (3, −2)
 *   N is between A and B     →  2·N − 1·A − 1·B   = (0, 0)     (2N = A + B)
 * </pre>
 */
final class Equation {

    /** The left side: each name and the number in front of it. A name with 0 is removed. */
    private final Map<String, Fraction> left = new HashMap<>();
    private Fraction rightX;
    private Fraction rightY;

    /** The equation for one instruction (see the table above). */
    Equation(Day07.Instruction instruction) {
        switch (instruction.type()) {
            case "at" -> {
                add(instruction.name(), Fraction.of(1));
                rightX = Fraction.of(instruction.x());
                rightY = Fraction.of(instruction.y());
            }
            case "from" -> {
                add(instruction.name(), Fraction.of(1));
                add(instruction.needs().getFirst(), Fraction.of(-1));
                rightX = Fraction.of(instruction.x());
                rightY = Fraction.of(instruction.y());
            }
            default -> { // "between"
                add(instruction.name(), Fraction.of(2));
                add(instruction.needs().get(0), Fraction.of(-1));
                add(instruction.needs().get(1), Fraction.of(-1));
                rightX = Fraction.ZERO;
                rightY = Fraction.ZERO;
            }
        }
    }

    /** The names on the left side. */
    Set<String> names() {
        return left.keySet();
    }

    /** The number in front of {@code name}; 0 if the name isn't in this equation. */
    Fraction numberInFrontOf(String name) {
        return left.getOrDefault(name, Fraction.ZERO);
    }

    Fraction rightX() {
        return rightX;
    }

    Fraction rightY() {
        return rightY;
    }

    /** this = this − times × other, on both sides of the equation. */
    void subtract(Equation other, Fraction times) {
        for (String name : other.left.keySet()) {
            add(name, other.left.get(name).times(times).negate());
        }
        rightX = rightX.minus(other.rightX.times(times));
        rightY = rightY.minus(other.rightY.times(times));
    }

    /** Divides both sides by {@code number}. */
    void divideBy(Fraction number) {
        left.replaceAll((n, _) -> left.get(n).dividedBy(number));
        rightX = rightX.dividedBy(number);
        rightY = rightY.dividedBy(number);
    }

    /** Adds {@code amount} to the number in front of {@code name}; removes the name if that becomes 0. */
    private void add(String name, Fraction amount) {
        Fraction sum = numberInFrontOf(name).plus(amount);
        if (sum.isZero()) {
            left.remove(name);
        } else {
            left.put(name, sum);
        }
    }

    @Override
    public String toString() {
        return left + " = (" + rightX + ", " + rightY + ")";
    }
}
