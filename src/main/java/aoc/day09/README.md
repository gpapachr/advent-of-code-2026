# Day 9: Peaceful Parlor

A mainboard is a grid of tiles: `#` obstructions, the traces `| - F 7 L J`, and damaged
traces `.` whose shape is unknown. Every trace connects in **exactly two** directions.

- **Part 1:** deduce as many damaged traces as logic allows, then add up the print time of
  every known trace: base cost × (1 + row + 1000 × column).
- **Part 2:** repair **every** damaged trace so that all traces form **one single closed loop**,
  then add up the print time of the whole board.

```bash
./run.sh 9                      # both answers
mvn test -Dtest=Day09Test       # only day 9's tests
```

| File | What's in it |
|---|---|
| `Shape.java` | The six traces: symbol, cost, and the two directions each connects |
| `Board.java` | The board stored in arrays: for every tile, a bit mask of the shapes it could still be |
| `Day09.java` | Part 1's reasoning, part 2's guessing, the small-loop check, the print time |

This README is about the **thinking**: how to get from the puzzle text to the solution, and
why each step is safe.

## 1. Find the rule hiding in the walkthrough

The puzzle never states the rule outright; it shows it in the worked example:

- *"the top left corner must be an F shape, since there is no trace above it or to its left"*
- *"must be a 7 shape, since it can't connect to anything above it, nor can it connect to an
  obstruction"*
- *"it must be a - shape, since there are already two adjacent traces connecting to it"*

Put together, that's one rule about every pair of neighbouring tiles:

> **"A connects towards B" must equal "B connects towards A".**
> An edge of the board or an obstruction never connects.

Before writing any Java, check your reading on the examples. A 30-line prototype reproduced
all three part 1 answers **and** the exact deduced boards the puzzle prints. Getting the
rules wrong is far more expensive than any coding mistake, so check them first.

## 2. Part 1: constraint propagation

This is how a Sudoku solver reasons. Each tile keeps a list of the shapes it **could** still
be, and the lists only ever get shorter.

1. **Start:** a `.` could be any of the 6 shapes; an intact trace is its own shape.
2. **Check a tile against its 4 neighbours.** For each direction, ask two questions about the
   neighbour's remaining shapes:
   - can it connect back to me?
   - can it **not** connect back to me?

   A shape of mine that points that way needs "yes" to the first question. A shape that
   doesn't point that way needs "yes" to the second. Shapes that fail are dropped.
3. **If a tile lost shapes,** its neighbours might lose some too, so put them on a to-do list.
4. **Repeat** until the to-do list is empty. A tile with one shape left is deduced.

On example 1: the top-left `.` can't point up or left, so only `F` survives. That `F` now
definitely points right, so its right neighbour must point left, and so on. That's the
puzzle's walkthrough, done automatically.

**Why this algorithm:**

- **Linear time.** A tile can lose at most 6 shapes, and each loss re-checks 4 neighbours,
  so it's **O(tiles)**. You can't do better, since every tile has to be read.
- **The order doesn't matter.** Whatever order the tiles are checked in, it ends in the same
  final state. That's why the to-do list can be a simple stack.
- **It deduces exactly what the puzzle deduces.** Some tiles stay undecided. The tests check
  the deduced boards cell by cell, undecided `.` cells included, not just the totals.

## 3. Part 2: when logic gets stuck, guess

The loop rule is **global**: it depends on the whole board, not on pairs of neighbours, so
part 1's local reasoning can't finish the job. Filling a grid with one loop through every
cell is the **Hamiltonian cycle** problem, which is NP-hard. No known algorithm is fast on
every possible board, so the standard method is the one people use on hard Sudokus with a
pencil:

```
solve(board):
    if every tile has one shape:  return board               (the answer)
    pick the undecided tile with the fewest shapes left
    for each shape it could still be:
        copy the board, fix that tile to that shape
        let part 1's reasoning fill in everything that forces
        if that's no contradiction and no small loop:
            result = solve(copy)
            if result isn't FAIL: return result
    return FAIL                                              (an earlier guess was wrong)
```

This is **backtracking**. The choices that make it work well:

- **Reuse part 1.** After each guess, `propagate` fills in everything the guess forces, so
  one guess usually decides a lot of tiles. It only starts from the guessed tile's
  neighbours, because nothing else can have changed.
- **Guess on a copy.** Undoing a wrong guess means throwing the copy away. There's no undo
  bookkeeping to get wrong.
- **Fewest options first.** A tile with 2 shapes left has a 50% chance per guess, and a wrong
  guess there gets ruled out fast. Choosing the most constrained variable first is the
  standard rule of thumb for backtracking.

## 4. Reject small loops early

The first version only checked "is it one loop?" at the very end, on a full board. A guess
that closes a small loop was only found out much later, after many more guesses built on top
of it.

The key observation: **once a loop closes, it can never open again.** A closed loop of decided
traces that doesn't include every trace means this board can never become one single loop.
So `hasSmallLoop` runs after every guess:

- From every decided trace not seen yet, walk along its connections without turning back.
- Reaching an undecided trace: the chain is still open, which is fine.
- Arriving back at the start: a closed loop. If it's shorter than the total number of
  traces, reject the guess.
- Every walked tile is marked as seen, so the whole check is O(tiles).

This also makes the final check free. Every board that reaches `solve` has passed
`hasSmallLoop`, so when every tile is decided, the board **must** be one loop.

This is called **pruning**: cutting off a branch of the search as soon as it's provably dead,
instead of exploring it to the end. It's the classic trick for loop puzzles like Slitherlink.

## 5. Make it fast: arrays instead of maps

The first working version stored the board as a `HashMap<Point, EnumSet<Shape>>`. It worked,
but part 2 took about 13 seconds, because **every guess copies the whole board**.

`Board` stores the same information in plain arrays:

- **One index per tile.** Tile (row, col) lives at `row * cols + col`, which is called
  row-major order. It's unique as long as `0 ≤ col < cols`, which is why `neighbour()` checks
  the edges **before** computing an index. Going right with `index + 1` would silently wrap
  onto the next row.
- **A bit mask per tile.** Bit `i` set means `Shape.values()[i]` is still possible. For
  example `0b000011` means "`|` or `-`". It's an `EnumSet`, packed into one `int`.
- **`CONNECTS[d]`:** the mask of shapes that point in direction `d`. Part 1's two questions
  become single bit operations:

  ```java
  shapes &= ~CONNECTS[d];   // drop the shapes that point this way
  shapes &=  CONNECTS[d];   // keep only the shapes that point this way
  ```
- **Copying a board is `possible.clone()`:** one array copy instead of thousands of objects.

| | HashMap version | Array version |
|---|---|---|
| Part 1 | 136 ms | 34 ms |
| Part 2 | 13,032 ms | 989 ms |

The algorithm didn't change at all: same reasoning, same guesses, same order. The complexity
is the same too. Each step got cheaper: no hashing, no `Point` objects created, and data
packed tightly in memory. First make it work in the clearest way, then change the data
structure if it's too slow.

## 6. Tests (examples from the puzzle only)

| Test | Checks |
|---|---|
| `part1Example`, `part1SmallAndLargeExamples` | 290521, 50104, 1853455 |
| `deducesTheSameBoardAsThePuzzle`, `deducesTheSameLargeBoardAsThePuzzle` | the deduced boards, cell by cell |
| `positionFactorFromThePuzzleText` | a `J` at the bottom-right of a 26 × 3 board costs 26338 |
| `part2Example`, `part2LargeExample` | 662985, 2663193 |
| `repairsTheSameBoardAsThePuzzle`, `repairsTheSameLargeBoardAsThePuzzle` | the repaired boards, cell by cell |
| `oneLoopVersusTwoSeparateLoops` | `F--7/L--J` is one loop; `F7F7/LJLJ` is two |
| `smallLoopIsRejectedEarly` | a closed small loop is rejected; an open chain and the full loop are not |

## The pattern to remember

When a puzzle says "fill in the unknowns so that every rule holds":

1. **Write each rule as a constraint** between the cells it involves.
2. **Propagate:** keep a set of possible values per cell, and shrink them until nothing
   changes. This alone often solves the easy cases (part 1).
3. **Search:** when propagation gets stuck, guess on a copy, the most constrained cell first,
   and propagate again after every guess.
4. **Prune:** check global rules (like "one single loop") as early as they can fail, not only
   at the end.
5. **Speed it up last:** compact data structures (arrays, bit masks) make the same search
   much faster.

The same recipe solves Sudoku, nonograms, Slitherlink, N-queens, and many AoC "deduce the
grid" puzzles.
