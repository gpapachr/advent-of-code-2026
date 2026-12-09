# Day 7: Lava Flows

The Elves need the emergency backup shovel, and the instructions place a set of named
locations on a 2D map. Each line places one location in one of three ways:

| Line | Meaning |
|---|---|
| `X is at 123,456` | X is at coordinates 123,456 |
| `Y is -2,+8 from X` | Y is X's position plus (−2, +8) |
| `Z is between X and Y` | Z is exactly halfway between X and Y |

- **Part 1:** where is the `SHOVEL`?
- **Part 2:** where is the `X`?

Things to keep in mind, all from the puzzle text:

- Lines come **in any order**: a location can need one that is defined further down.
- Some lines **can never be worked out**: in the example, `G is +0,-0 from H` needs H, which
  nothing defines. The text also warns about "a lot of extra unrelated instructions".

## How to run it

```bash
./run.sh 7                      # downloads the input if needed, prints both answers
mvn test -Dtest=Day07Test       # runs only day 7's tests
```

## Files

| File | What it is |
|---|---|
| `Day07.java` | reading the input, part 1, part 2 |
| `Equation.java` | one instruction written as an equation (part 2) |
| `Fraction.java` | exact fractions such as 1/2, so halving never rounds (part 2) |

Each line becomes an `Instruction(name, type, x, y, needs)`, where `needs` lists the
locations it depends on: none for `at`, one for `from`, two for `between`. Java's
`Long.parseLong` accepts a leading `+`, so offsets like `+17` and `+0` parse as they are.

## Part 1: follow the instructions

Go through the whole list again and again. Each time, work out every instruction whose
needed locations are all known already. Stop as soon as the SHOVEL is known, or when a whole
pass finds nothing new (then it can't be found, and the program says so).

```java
while (found something new last time && SHOVEL not known yet) {
    for (each instruction) {
        if (its location isn't known && everything it needs is known) {
            work it out and remember it
        }
    }
}
```

`workOut` is three plain cases:

- `at`: the given coordinates
- `from`: the other location plus the offset
- `between`: the average of the two locations

### The example, pass by pass

```
A is at 10606,13707
B is +17,-161 from A
C is -91,+60 from D
E is at 10379,13888
G is +0,-0 from H
SHOVEL is between F and C
F is at 9960,13817
D is between E and B
```

| Pass | Line | Result |
|---|---|---|
| 1 | A | `at`: **10606,13707** |
| 1 | B | A is known: 10606+17, 13707−161 = **10623,13546** |
| 1 | C | needs D: not yet |
| 1 | E | `at`: **10379,13888** |
| 1 | G | needs H: never |
| 1 | SHOVEL | needs C: not yet |
| 1 | F | `at`: **9960,13817** |
| 1 | D | E and B are known: halfway = **10501,13717** |
| 2 | C | D is known: 10501−91, 13717+60 = **10410,13777** |
| 2 | SHOVEL | F and C are known: halfway = **10185,13797** ✓ |

**Cost:** each pass reads all L lines and must find at least one new location to continue,
so at most L passes: **O(L²)** in the worst case (when every pass unlocks only one more
location). A to-do-list version (Kahn's algorithm, see below) does it in O(L); this version is
kept because it is the easiest to follow.

## Part 2: when following isn't enough

Following the instructions forwards doesn't reach the X: the program reports that it can't be
worked out. The puzzle's hint, "check your location instructions again", points at what's
missing: every instruction is an exact **fact**, and facts can be used in any direction:

- `Y is -2,+8 from X` also tells you X if you know Y.
- `Z is between X and Y` also tells you X if you know Z and Y: X = 2·Z − Y.
- Unknown locations can even **cancel out** without ever being found (example below).

The fully general way to use every fact is to write each instruction as an **equation** and
solve them all together.

### Instructions as equations (`Equation.java`)

| Line | Equation |
|---|---|
| `N is at 5,7` | `N = (5, 7)` |
| `N is +3,-2 from B` | `N − B = (3, −2)` |
| `N is between A and B` | `2·N − A − B = (0, 0)` (because 2·N = A + B) |

x and y follow the same equation with different numbers on the right, so each `Equation`
keeps both right sides and one solve gives both coordinates.

### Why fractions (`Fraction.java`)

Solving divides a lot (by 2 and by other numbers), so in-between values like 5/2 appear.
`double` would slowly collect rounding errors and could give a wrong answer, so values are
kept as exact fractions (top/bottom with `BigInteger`). At the end, `toLong()` checks the
answer is a whole number.

### Solving them: the school method (`solveFor`)

This is the method for simultaneous equations taught at school, also called
**Gaussian elimination**. We keep a list of **solved** equations, each solved for one name:
that name has a 1 in front of it and appears in no other solved equation. Each new
equation goes through three steps:

1. **Substitute:** every name in it that already has a solved equation is replaced using that
   equation, so it disappears from the new one.
2. **Pick** one of the names left and divide the equation so it has a 1 in front. The target
   (X) is never picked while there's another name left, so it ends up alone.
3. **Clean up:** remove the picked name from every older solved equation, using the new one.

If an equation becomes empty in step 1, it adds nothing new and is skipped.
At the end, the target is found if its solved equation is just `1·X = (x, y)`. Otherwise
the instructions don't pin it down, and the program says so instead of guessing.

### Example: unknowns that cancel out

```
X is between H and S
N is between S and H
N is at 4,6
```

H and S are never defined, so following the instructions can't find X. As equations:

```
2·X = H + S
2·N = S + H      →  same right side, so X = N
N   = (4, 6)     →  X = (4, 6)
```

### Example: reading backwards, step by step (x only)

```
X is +1,+1 from A
B is between A and C
B is +2,+2 from C
C is at 0,0
```

| Line | Equation | After step 1 (substitute) | Picked → solved as |
|---|---|---|---|
| `X … from A` | X − A = 1 | (nothing solved yet) | A: `A − X = −1` |
| `B … between A and C` | 2B − A − C = 0 | A replaced: 2B − C − X = −1 | B: `B − ½C − ½X = −½` |
| `B … from C` | B − C = 2 | B replaced: −½C + ½X = 5/2 | C: `C − X = −5` (cleans B up to `B − X = −3`) |
| `C is at 0,0` | C = 0 | C replaced: X = 5 | X: **`X = 5`** |

The y coordinate works the same way, so X is at **5,5**. Which name gets picked in step 2
depends on the order the names come out of a `HashMap`. A different pick takes different
steps but always gives the same answer.

**Cost:** for each of the L lines, step 3 may touch every solved equation, and equations can
grow to mention many names: **O(L · N²)** in the worst case for N names. There is no known
linear-time method for solving general systems of equations; this is the standard one.

## Tests (`Day07Test.java`)

| Test | Checks |
|---|---|
| `part1Example` | the puzzle's example → `10185,13797` |
| `part1RulesFromThePuzzleText` | the numbers in the rules: 123,456 → 121,464 → halfway 122,460 |
| `part2SolvesTheExampleShovelToo` | the equation solver gets the same example answer as part 1 |
| `part2ReadsInstructionsBackwards` | the step-by-step example above → `5,5` |
| `part2UnknownsCancelOut` | X = N even though H and S stay unknown → `4,6` |
| `part2SaysSoWhenXIsNotPinnedDown` | X between A and an unknown B → an error, not a guess |

## Possible improvements

- **Part 1 in O(L):** Kahn's algorithm. Every instruction counts how many of its needed
  locations are still unknown. When a location becomes known, the instructions waiting for it
  count down, and any that reach 0 are worked out next. Each line is handled once, whatever
  the order.
- **Stricter checks:** part 1's `between` uses whole-number division, and part 2 skips an
  impossible equation like `0 = 5` silently. Neither should happen with valid instructions
  ("exactly halfway", no contradictions), but both could throw an error instead.
