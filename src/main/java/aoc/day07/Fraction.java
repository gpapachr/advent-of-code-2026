package aoc.day07;

import java.math.BigInteger;

/**
 * An exact fraction: numerator / denominator, like 3/4.
 *
 * <p>Halving happens all the time in this puzzle, and decimals (double) would slowly collect
 * rounding errors, so we keep exact fractions instead. BigInteger, because the numbers can
 * grow while equations are combined.
 *
 * <p>Always kept in lowest terms with a positive bottom (2/4 becomes 1/2, 1/-2 becomes -1/2).
 */
record Fraction(BigInteger numerator, BigInteger denominator) {

    static final Fraction ZERO = of(0);
    static final Fraction ONE = of(1);

    Fraction {
        if (denominator.signum() < 0) {
            numerator = numerator.negate();
            denominator = denominator.negate();
        }
        BigInteger gcd = numerator.gcd(denominator);
        if (gcd.signum() != 0) {
            numerator = numerator.divide(gcd);
            denominator = denominator.divide(gcd);
        }
    }

    static Fraction of(long wholeNumber) {
        return new Fraction(BigInteger.valueOf(wholeNumber), BigInteger.ONE);
    }

    // a/b + c/d = (a·d + c·b) / (b·d)
    Fraction plus(Fraction other) {
        return new Fraction(numerator.multiply(other.denominator).add(other.numerator.multiply(denominator)),
                denominator.multiply(other.denominator));
    }

    Fraction minus(Fraction other) {
        return plus(other.negate());
    }

    // a/b × c/d = (a·c) / (b·d)
    Fraction times(Fraction other) {
        return new Fraction(numerator.multiply(other.numerator), denominator.multiply(other.denominator));
    }

    // a/b ÷ c/d = (a·d) / (b·c)
    Fraction dividedBy(Fraction other) {
        return new Fraction(numerator.multiply(other.denominator), denominator.multiply(other.numerator));
    }

    Fraction negate() {
        return new Fraction(numerator.negate(), denominator);
    }

    boolean isZero() {
        return numerator.signum() == 0;
    }

    /** The value as a whole number; fails if it isn't one (a location must be on whole coordinates). */
    long toLong() {
        if (!denominator.equals(BigInteger.ONE)) {
            throw new ArithmeticException(this + " is not a whole number");
        }
        return numerator.longValueExact();
    }

    @Override
    public String toString() {
        return denominator.equals(BigInteger.ONE) ? numerator.toString() : numerator + "/" + denominator;
    }
}
