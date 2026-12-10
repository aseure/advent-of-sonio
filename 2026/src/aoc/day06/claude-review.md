# Review of `src/aoc/day06/solution.clj`

## Summary

Both parts run on your input. Part 1 counts 59 server errors. Part 2 returns the ten paths ranked by p95, from `/api/v2/me` at 3,832,000 µs down to `/api/v2/exams` at 37,000 µs. I couldn't check them against the puzzle's example or the accepted answers, because I don't have the puzzle text.

This is a clear step up from day 5. `parse` turns each line into a map once, and both parts are short pipelines over those maps, which is the habit the last three reviews asked for. Durations are converted to one unit, as integers. The sort in `part2` uses a compound key with a tie-break that the code states explicitly.

The main thing to check is the percentile formula. It isn't one of the usual definitions, and it gives different values from the most common one for two paths.

## Bugs

### 1. The p95 index formula is unusual (`src/aoc/day06/solution.clj:35`)

`(math/ceil (* 0.95 (dec size)))` mixes two conventions. Multiplying by `(dec size)` comes from the interpolation methods, which work on positions 0 to n−1. Rounding up comes from the nearest-rank method, which works on ranks 1 to n. The two usual definitions are:

- **nearest rank:** the value at rank ⌈0.95 × n⌉, counted from 1;
- **linear interpolation:** a weighted average of the two values on either side of position 0.95 × (n − 1).

Your formula gives the same value as nearest rank for eight paths. For the other two it gives a different value: `/api/v2/ehr/hl7` is 2,869,000 µs instead of 2,757,000 µs, and `/socket/websocket` is 174,000 µs instead of 173,000 µs. On this input the ranking doesn't change, so the bug may not show in the answer. But if the puzzle asks for p95 values, or another input has paths with close values, it will.

Hint: find the sentence in the puzzle that defines p95, and work it out by hand on a list of 20 numbers, then on a list of 21. Then compare with what `compute-p95` returns for the same lists.

### 2. What does part 2 return? (`src/aoc/day06/solution.clj:41`)

`part2` returns the whole ranking, as a sequence of `[path µs]` entries. That's useful while you explore, but it probably isn't the answer. The puzzle more likely asks for the slowest path, the top N, or a value in milliseconds. The day 5 review made the same point. Decide which piece the puzzle wants, and return only that.

## Idioms and gotchas

### 1. `parse-duration` regexes aren't anchored (`src/aoc/day06/solution.clj:12-13`)

`re-find` with `#"(\d+)ms"` finds the first place in the string where the pattern matches, not the whole value. On `1.5ms` it would skip `1.` and return `5ms`, so you'd get 5,000 µs instead of 1,500 µs, with no error. Your input has no decimal durations, so this doesn't affect today's answer. It's the same family of trap as `re-matches` on day 5 and day 6, from the opposite direction. `re-find` matches too little of the string, `re-matches` matches the whole of it.

A pattern that describes the whole line with `re-matches` closes both doors at once. It also lets the duration's number and unit come out as two groups, so `parse-duration` can become a lookup in a small table, like `units` on day 5:

```clojure
;; before
(def ^:private re-log #" (.*) -> (\d+) in (.*)$")

;; after
(def ^:private re-log #"(\S+) (\S+) -> (\d{3}) in (\d+)(ms|µs)")
```

With `re-matches`, a line that doesn't have this shape returns `nil` instead of half a map.

### 2. Two `update-vals` passes where one would do (`src/aoc/day06/solution.clj:39-40`)

`path->durations` exists only to be passed to the next line. A single `update-vals` with a function that does both steps is shorter and doesn't need the intermediate name:

```clojure
;; before
(let [path->durations (update-vals (group-by :path (parse input)) (partial map :duration))
      path->p95 (update-vals path->durations compute-p95)]
  ...)

;; after
(-> (group-by :path (parse input))
    (update-vals #(compute-p95 (map :duration %))))
```

## Naming and structure

### 1. `:duration` doesn't say its unit (`src/aoc/day06/solution.clj:20`)

The value is in microseconds, but nothing in the name says so. Part 2's output prints `3832000` with no unit, and someone reading it could easily take it for milliseconds. `:duration-us` or `:micros` puts the unit where the value is used. In a codebase that mixes units this is a common source of bugs, so it's worth the habit.

### 2. `compute-p95` (`src/aoc/day06/solution.clj:32`)

Every function computes something, so `compute-` adds nothing. And the `0.95` is hardcoded in both the name and the body. Taking the percentile as an argument, `(percentile 0.95 durations)`, costs nothing and makes the function reusable if part 2 later asks for p50 or p99.

## What is done well

- **Parsing once into maps** (`:16-25`). `parse` returns one `{:path … :status … :duration …}` map per line, and neither part goes back to the raw strings. This is exactly what the earlier reviews asked for.
- **One unit, as integers** (`:10-14`). Converting milliseconds to microseconds keeps every duration a `long`, so there is no floating-point rounding and the values compare correctly. Many people would have converted microseconds down to fractional milliseconds instead.
- **`(<= 500 (:status %) 599)`** (`:29`). Chained comparison reads like the math it expresses.
- **`vec` before `nth`** (`:33`). `sort` returns a seq, on which `nth` is linear. Converting to a vector first makes the lookup constant time, a detail many developers miss.
- **A compound sort key with `juxt`** (`:41`). Descending p95 with an alphabetical tie-break, in one expression, with the tie rule stated in code. The day 5 review asked for exactly this.

## What to learn next

1. **Matching the whole line.** Three days in a row, a regex matched too much or too little of the string. Get used to writing one `re-matches` pattern that describes the line's full shape, with a group for each field you need.
2. **Composing functions inline.** `#(f (map :k %))` or `(comp f (partial map :k))` inside a single `update-vals`, instead of a chain of intermediate maps that are each used once.
