# Day 8: Word Pass

A short **seed** grows into a very long string. On step N, the N letters starting at the Nth
letter are copied, **reversed**, to the end. The password is a slice of that string.

- **Part 1:** read the password at the given start.
- **Part 2:** the same, but 100,000,000,000,000 letters further in.

```bash
./run.sh 8                      # both answers
mvn test -Dtest=Day08Test       # only day 8's tests
```

This README is about the **thinking**: how to get from the puzzle text to a solution that
answers part 2 in a fraction of a millisecond, and why each step is safe.

## 1. Start with the obvious solution, and know its limits

Read the rules literally: keep a `StringBuilder`, run the steps, stop once it's long enough,
cut out the password. That's `extend` and `part1`:

```java
for (int i = 2 * step - 2; i >= step - 1; i--) {   // the N letters from the Nth, last to first
    text.append(text.charAt(i));
}
```

Before moving on, ask **what it costs**: every letter up to the password is built and stored,
so O(start) time and memory. Fine for a start of 60 or a few million. Part 2's start is
10^14: at one byte a letter that's **100 TB**. The obvious solution can't do part 2, so we need
a different idea, not a faster version of the same one.

Keep the obvious solution anyway: it becomes the **reference** that the clever one is tested
against (section 6).

## 2. Ask: what do I actually need?

Not the string, only the **16 letters** of the password. So the real question is:

> What is the letter at position p, **without** building everything before it?

Asking "what's the smallest thing I need to compute?" is the habit that unlocks most "the
number is huge" puzzles.

## 3. Look for structure in the rules

Two things stand out once you write the rules down carefully.

**Every new letter is a copy of an older letter.** Nothing new is ever invented; the seed is
the only original text. So any letter can be followed back, copy by copy, to the seed.

**Where everything sits can be calculated.** Step N adds N letters, so before step N the
string has `seed + 1 + 2 + … + (N−1) = seed + (N−1)·N/2` letters. That's a
**triangular number**, a closed formula: no need to simulate to know where step N writes.

Counting from 0 (as Java does), step N copies positions `N−1 … 2N−2`, and writes them reversed.
So the first letter it writes is a copy of `2N−2`, the next of `2N−3`, and so on:

```
letter j (counting from 0) of step N's block  =  copy of position  2N − 2 − j
```

Check on the example, step 3: `abcdeacb` + reverse(`c d e`) = `abcdeacb` + `e d c`.
Position 8 is the block's letter j = 0, a copy of 2·3 − 2 − 0 = **4**, which is `e` ✓.

## 4. Turn the structure into an algorithm: follow the copies

```
letterAt(p):
    while p is past the seed:
        N          = the step that wrote p        ← from the triangular-number formula
        blockStart = seed + (N−1)·N/2
        j          = p − blockStart
        p          = 2N − 2 − j                   ← the letter it was copied from
    return seed[p]
```

This is a **reduction**: "the letter at p" becomes "the letter at a smaller position", until
it's small enough to answer directly. The same shape as recursion, written as a loop.

**Finding N without a loop over all steps.** We need the smallest N with
`N(N+1)/2 > p − seed`. Since `N(N+1)/2 ≈ N²/2`, the answer is about `√(2·(p − seed))`: one
`Math.sqrt`. Floating point can be off by one for huge numbers, so `stepThatWrote` nudges the
guess up or down until the inequality holds exactly. Guess with floating point, confirm with
exact integers.

## 5. Make sure it's right: correctness and termination

Three facts make `letterAt` trustworthy:

1. **Letters never change once written.** Steps only append. So the letter a step copied
   back then is still there now, and following the copy finds it.
2. **Every jump goes strictly backwards.** The copied letter is at most position 2N−2 and the
   block starts at `seed + (N−1)·N/2`. With a seed of at least 2 letters the copy always comes
   from before the block. So p keeps shrinking and the loop must end in the seed. (This
   "something strictly decreases" argument is how you prove a loop terminates.)
3. **The one exception is a 1-letter seed:** step 2 would have to copy a letter that step 2
   itself is writing. The code detects `copiedFrom >= blockStart` and throws instead of
   looping forever.

## 6. Trust, but verify: test the clever version against the simple one

The clever version is easy to get subtly wrong (off by one, 0 vs 1 counting). The simple
version is almost impossible to get wrong. So the strongest test,
`traceBackMatchesTheBuiltStringEverywhere`, builds 200,000 letters the simple way for three
seeds and checks **every** position against `letterAt`. If both agree on 600,000 letters, the
formulas match the rules.

This is called **differential testing**: two independent implementations must agree.

## 7. Why it's so fast

A position around N²/2 jumps back to around 2N: roughly its **square root**. Square roots
shrink numbers extremely fast. The first letter of the part 2 example:

```
100,000,000,000,059 → 26,534,396 → 12,147 → 258 → 44 → 13 → 4 (in the seed: 'e')
```

Six jumps from 10^14. Each jump takes the square root, so the number of jumps grows like
**log log p**: from 10^18 it's still only about 5–6.

| | Time | Memory |
|---|---|---|
| Part 1, building the string | O(start + length) | O(start + length) letters |
| Part 2, tracing back | **O(length × log log start)** | **O(1)** |

## 8. Details that bite

- **Counting from 1 vs 0.** The puzzle says "the 60th letter", Java's `charAt(59)`. Convert
  once, at the edge (`start − 1`), and use 0-based everywhere inside.
- **Overflow.** `start` doesn't fit in an `int`, so it's a `long`. `N·(N+1)/2` with N around
  1.4×10^7 is about 10^14, well inside `long`'s 9.2×10^18.
- **Floating point.** `Math.sqrt` on huge numbers can land one off; never trust it for an
  exact answer without checking with integers.

## The pattern to remember

When a puzzle builds something **huge by copying or repeating its own earlier parts**, and asks
for a few positions in it:

1. Don't build it.
2. Work out, by formula, **which earlier position** a given position came from.
3. Jump back until you reach the part you know.
4. Test against a brute-force builder on small sizes.

The same idea solves "find the k-th character" puzzles (strings that double, reverse, or
repeat each round), dragon-curve folds, and decoding compressed strings at an index.
