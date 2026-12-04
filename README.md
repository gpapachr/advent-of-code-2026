# Advent of Code 2026 (Java 25)

A ready-made input/output setup so each day only needs the algorithm.

## One-time setup

Get your session cookie: log in at adventofcode.com, open the browser dev tools,
then go to Storage/Application > Cookies > `session`. Save it in either place:

```bash
echo 'your-session-cookie' > .aoc-session    # gitignored
# or
export AOC_SESSION='your-session-cookie'
```

Optional: AoC asks automated tools to identify themselves. Set
`AOC_USER_AGENT` to something like `github.com/you/advent-of-code-2026 by you@example.com`.

## Daily workflow

```bash
./run.sh        # today's puzzle (in December, days 1-12)
./run.sh 3      # a specific day
```

**First run** for a day:
1. downloads the input to `inputs/dayNN.txt` (only once, then reused)
2. creates `src/main/java/aoc/dayNN/DayNN.java` and `src/test/java/aoc/dayNN/DayNNTest.java`

**Next runs** compile and print the answers to part 1 and part 2 with timings.
A part that returns `null` shows as "not solved yet".

Check against the example with the generated test: paste the example into
`EXAMPLE`, set the expected answer, remove `@Disabled`, and run `mvn test`.

## Helpers (`aoc.core`)

| `Input` method       | Returns                                      |
|----------------------|----------------------------------------------|
| `raw()`              | the whole input as a string                  |
| `lines()`            | `List<String>`                               |
| `blocks()`           | sections split on blank lines, as `Input`s   |
| `grid()`             | `char[][]`, indexed `[row][col]`             |
| `numbers()`          | every integer in the input as `long[]`       |
| `numbersPerLine()`   | `List<long[]>`, one array per line           |

`Point(row, col)` has the 4/8 directions, `neighbours4/8()`, `manhattan()`, `inBounds(grid)` and `at(grid)`.
