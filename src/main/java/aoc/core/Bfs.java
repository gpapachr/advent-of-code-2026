package aoc.core;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.function.Function;

/**
 * Breadth-first search (BFS): the fewest steps from a starting point to everything reachable.
 *
 * <p>BFS explores in waves. First the start itself (0 steps), then everything 1 step away,
 * then everything 2 steps away, and so on. A queue keeps that order: whatever is found first
 * is handled first. Because the waves grow one step at a time, the first time we reach
 * something is always by the shortest route, so its distance never needs to be updated.
 *
 * <p>It works on anything with "neighbours": lights wired together, cells of a grid, states
 * of a machine. You only say how to get the neighbours of one thing.
 *
 * <pre>{@code
 * // A graph stored as a map from each node to the nodes it connects to:
 * Map<Integer, Integer> steps = Bfs.distancesFrom(start, wires::get);
 *
 * // A grid, moving up/down/left/right through cells that aren't walls:
 * Map<Point, Integer> steps = Bfs.distancesFrom(start,
 *         p -> p.neighbours4().stream().filter(n -> n.inBounds(grid) && n.at(grid) != '#').toList());
 * }</pre>
 *
 * <p>Time O(V + E) and space O(V), for V things reached and E connections between them.
 */
public final class Bfs {

    private Bfs() {
    }

    /**
     * The fewest steps from {@code start} to every reachable thing, the start itself at 0.
     * Things that can't be reached are not in the map.
     *
     * @param start      where to begin
     * @param neighbours how to get the things one step away from a given thing
     */
    public static <T> Map<T, Integer> distancesFrom(T start, Function<T, ? extends Collection<T>> neighbours) {
        Map<T, Integer> distance = new HashMap<>(); // also the "already visited" list
        Queue<T> queue = new ArrayDeque<>();        // things found but not explored yet, in order

        distance.put(start, 0);
        queue.add(start);

        while (!queue.isEmpty()) {
            T current = queue.poll();               // the oldest found, so the closest one
            int next = distance.get(current) + 1;   // its neighbours are one step further

            for (T neighbour : neighbours.apply(current)) {
                if (!distance.containsKey(neighbour)) { // first visit = shortest route
                    distance.put(neighbour, next);
                    queue.add(neighbour);
                }
            }
        }
        return distance;
    }
}
