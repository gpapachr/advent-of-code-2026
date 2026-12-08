# Day 6: Obscured Airfield

The airfield lights form a **square grid**. Each light is wired to the lights directly
above, below, left and right of it. There are no diagonal wires. The input lists the wires,
but the light IDs say nothing about where a light sits: the layout has to be worked out
from the wires alone.

- **Part 1:** which light is exactly in the middle of the grid?
- **Part 2:** three lights are pinned to fixed coordinates. Lay the grid down so they sit on
  their pins, then give the coordinates of light 2026.

## The input

```
7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3
```

Each line is `light-neighbour,neighbour,...`, so `5-7,6,2` means light 5 is wired to 7, 6
and 2. The example unfolds into:

```
4--9--2
|  |  |
1--6--5
|  |  |
3--8--7
```

### Two traps when reading it

1. **Wires go both ways, and not every light has its own line.** Light 4 has no line: it
   only appears in the lines of 1 and 9. So every wire `a-b` is recorded on **both** `a` and
   `b`. Otherwise light 4 would look like it has no wires at all. (In the real input, 108 of
   the 1681 lights have no line of their own.)
2. **IDs are labels, not positions.** Light 6 being in the middle has nothing to do with the
   number 6.

`parseWires` turns the input into a `Map<Integer, Set<Integer>>`: each light → the lights
it's wired to.

## What the wires tell us

Counting each light's wires tells us what kind of spot it's in:

| Wires | Position | In a 41 × 41 grid |
|---|---|---|
| 2 | corner | 4 |
| 3 | edge | 4 × 39 = 156 |
| 4 | inside | 39 × 39 = 1521 |

So **the corners are the lights with exactly 2 wires** (`findCorners`). Everything else
starts from there.

## The tool: BFS (breadth-first search)

BFS counts the **fewest steps** from a starting light to every other light. It explores in
waves: the start (0 steps), then everything 1 step away, then 2 steps away, and so on. A
queue keeps that order: whatever is found first is explored first. Because the waves grow
one step at a time, the first time a light is reached is always by the shortest route.

It lives in `aoc.core.Bfs` so other days can reuse it:

```java
Map<Integer, Integer> steps = Bfs.distancesFrom(corner, wires::get);
```

## Part 1: the middle light

**The middle is the only light that is equally far from all four corners.**

1. Find the 4 corners (the lights with 2 wires).
2. Run BFS from each corner.
3. Return the light whose step count is the same from all four.

In the example, light 6 is 2 steps from each of 4, 2, 3 and 7. No other light is: light 9,
for instance, is 1 step from 4 and 2 but 3 steps from 3 and 7.

This doesn't need the grid size, but the grid must have an odd side so there is exactly one
middle light. In the real 41 × 41 grid, the middle is 20 + 20 = 40 steps from every corner.

## Part 2: laying the grid down

Neighbouring lights are 1 step apart, so the grid's **shape** is fixed by the wires. What
isn't fixed is its **direction**: the same grid could be turned or flipped. Think of a photo
lying on a table: you know what's in it, but it could be turned or face-down. The three
pinned lights say how to lay it.

### Step 1: draw the grid ourselves (`drawGrid`)

Give every light a `(row, col)` in our own drawing. It has the right shape but may be facing
the wrong way, which is fine for now.

Call one corner **A** and put it at `(0, 0)`. The corner **closest** to A is a neighbouring
corner (the opposite one is twice as far); call it **B**, at `(0, side)`, where `side` is the
number of steps from A to B. BFS from both gives, for any light:

```
steps from A = row + col
steps from B = row + (side − col)
```

Two equations, two unknowns:

```
row = (stepsA + stepsB − side) / 2
col = (stepsA − stepsB + side) / 2
```

Example, with A = 4 and B = 2 (side = 2):

| Light | Steps from A | Steps from B | row | col |
|---|---|---|---|---|
| 4 | 0 | 2 | (0+2−2)/2 = 0 | (0−2+2)/2 = 0 |
| 6 | 2 | 2 | (2+2−2)/2 = 1 | (2−2+2)/2 = 1 |
| 7 | 4 | 2 | (4+2−2)/2 = 2 | (4−2+2)/2 = 2 |
| 3 | 2 | 4 | (2+4−2)/2 = 2 | (2−4+2)/2 = 0 |

All match the picture.

### Step 2: find the right orientation (`place`)

A square can be laid down in exactly **8 ways**: 4 turns, each either face-up or flipped.
As formulas on a position `(r, c)` (the `ORIENTATIONS` list):

| | 0° | 90° | 180° | 270° |
|---|---|---|---|---|
| **face-up** | `(r, c)` | `(c, −r)` | `(−r, −c)` | `(−c, r)` |
| **flipped** | `(r, −c)` | `(−c, −r)` | `(−r, c)` | `(c, r)` |

For each of the 8:

1. **Turn** our drawing that way.
2. **Slide** it so one pinned light lands exactly on its pin:
   `slide = pin − turned position`.
3. **Check** that the other pinned lights land on their pins too (`allPinsFit`).

Exactly one orientation passes.

**Why three pins?** One pinned light fixes the slide but not the turn: the grid could
still spin around it. Two fix almost everything, except a flip across the line joining
them. The third rules that out.

**Is the first number "x" or "row"?** It doesn't matter. The coordinates are just pairs of
numbers, and trying all 8 orientations covers both readings.

### Step 3: place the light we're asked about

Apply the same turn and slide to that light's position in our drawing.

### Example

Pins: light 1 → `11,20`, light 2 → `10,22`, light 3 → `12,20`.
Our drawing has 1 at `(1,0)`, 2 at `(0,2)`, 3 at `(2,0)` and 7 at `(2,2)`.

- **Orientation "as drawn":** the slide that moves light 1 from `(1,0)` to `(11,20)` is
  `(10,20)`.
- **Check:** light 2 → `(0,2) + (10,20) = (10,22)` ✓ and light 3 →
  `(2,0) + (10,20) = (12,20)` ✓.
- **Light 7:** `(2,2) + (10,20) =` **`12,22`**.

The example needs no turn, so the tests also check a turned and a flipped version of it
(`part2FindsATurnedGrid`, `part2FindsAFlippedGrid`).

## Complexity

V = lights (1681), E = wires (3280).

| Step | Time | Space |
|---|---|---|
| Read the wires | O(V + E) | O(V + E) |
| Part 1: 4 BFS runs + one pass over the lights | O(V + E) | O(V) |
| Part 2: 2 BFS runs to draw the grid | O(V + E) | O(V) |
| Part 2: 8 orientations × 3 pins | O(1) | O(1) |

Both parts are **O(V + E)**: every light and every wire is handled a fixed number of times.
