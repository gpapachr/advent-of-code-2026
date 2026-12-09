package aoc.day09;

import aoc.core.Point;

import java.util.Set;

enum Shape {
    VERTICAL('|', 2, Point.UP, Point.DOWN),
    HORIZONTAL('-', 3, Point.LEFT, Point.RIGHT),
    F('F', 5, Point.DOWN, Point.RIGHT),
    SEVEN('7', 7, Point.DOWN, Point.LEFT),
    L('L', 11, Point.UP, Point.RIGHT),
    J('J', 13, Point.UP, Point.LEFT);

    final char symbol;
    final int cost;
    private final Set<Point> directions;

    Shape(char symbol, int cost, Point first, Point second) {
        this.symbol = symbol;
        this.cost = cost;
        this.directions = Set.of(first, second);
    }

    boolean connects(Point direction) {
        return directions.contains(direction);
    }

    static Shape of(char symbol) {
        for (Shape shape : values()) {
            if (shape.symbol == symbol) {
                return shape;
            }
        }
        throw new IllegalArgumentException("Not a trace: '" + symbol + "'");
    }
}
