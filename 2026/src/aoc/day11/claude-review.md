# Review of `src/aoc/day11/solution.clj`

## Summary

Both parts give the statement's example answers: 3 for part 1 and 78 for part 2. On your input they give 186 and 14114. I couldn't check those against the accepted answers.

The code is short and each function has one job. The two off-by-ones you fixed along the way, the wait before a 5th attempt and the timeout of a 5th attempt, are gone. What's left is the rule "at most 4 attempts, stop at the first `ok`" being written three times, as three different numbers, and two functions that depend on a property of the input rather than on the rules.

## Bugs

None found on this input. Idiom 1 describes input that the code would get wrong.

## Idioms and gotchas

### 1. Both parts assume the script stops at the first `ok` (`src/aoc/day11/solution.clj:15-16`, `:33-38`)

The statement says attempts after an `ok` *never happen*, not that they aren't listed. Your code relies on them not being listed:

- `successful?` looks at the **last** outcome of the line. On `ok fail`, the message succeeds on its first attempt, but `peek` returns `"fail"`, so it's counted as failed.
- `duration` walks **every** outcome up to index 3. On `fail ok timeout`, the `timeout` after the `ok` adds 30 seconds, and its wait adds 4 more.

No line in your input continues after an `ok`, so neither answer is affected. But both functions would be simpler and safer if they started from the attempts that actually happen, computed once. `take` handles the 4-attempt limit, and `split-with` splits at the first `ok`:

```clojure
(split-with #(not= "ok" %) ["fail" "timeout" "ok" "fail"])
;; => [("fail" "timeout") ("ok" "fail")]
```

### 2. The attempt limit is written three times, three ways (`src/aoc/day11/solution.clj:15`, `:24`, `:29`)

`(< (count attempts) 5)`, `(< 0 n 4)` and `(< n 4)` all encode `MAX_RETRY=3`, each differently. The `5` and the `(< 0 n 4)` are both off-by-one-shaped expressions of the same rule, and you already had to fix two of them. In Clojure, name the rule once with a `def`, for example `(def ^:private max-attempts 4)`, and better still, apply it once, with `(take max-attempts outcomes)` before anything else looks at the outcomes. Then neither part can disagree with the other.

### 3. `int` around `math/pow` (`src/aoc/day11/solution.clj:25`)

`math/pow` works in doubles and `int` truncates the result back. For 2, 4 and 8 that's exact, but the round trip says "floating point" where the domain is integers. `(bit-shift-left 1 n)` is the integer power of two, and reads as "doubling" to anyone who knows backoff code.

### 4. A `reduce` that tracks an index by hand (`src/aoc/day11/solution.clj:34-37`)

The accumulator carries `n` only to know each outcome's position. Clojure has `map-indexed` for that. Or, once you have the list of attempts that happen (idiom 1), you don't need positions at all: there is one wait per retry, so `(range 1 (count attempts))` gives the retry numbers, and the timeouts are a `count` of a `filter`.

```clojure
;; before
(reduce (fn [{:keys [n duration]} attempt] ...) {:n 0 :duration 0} attempts)

;; after
(+ (reduce + (map backoff-seconds (range 1 (count attempts))))
   (* 30 (count (filter #{"timeout"} attempts))))
```

## Naming and structure

### 1. `duration` the key shadows `duration` the function (`src/aoc/day11/solution.clj:34`)

Inside the reducing function, `duration` is a number, while it's also the name of the function being defined. It works because the function isn't called recursively, but it's the same trap as `mod` (day 7), `version-bump` (day 8) and `patient-id` (day 10). It's the fourth time, so it's worth setting up clj-kondo, which flags it as you type.

### 2. `attempts` holds outcomes, not attempts (`src/aoc/day11/solution.clj:12`)

The line lists what *would* happen at each attempt, including outcomes that never get played. Calling that `attempts` is what made "count everything in `attempts`" look correct. `:outcomes` for the script, and `attempts` for the ones that happen, keeps the distinction the puzzle is built on.

### 3. `step-duration` (`src/aoc/day11/solution.clj:28`)

"Step" is the reduce's vocabulary. The function returns the timeout cost of one attempt, so `timeout-seconds` or `attempt-cost` says what it computes.

## What is done well

- **Destructuring the line** (`:11`). `[id & attempts]` separates the ID from the outcomes in one step.
- **Splitting the cost into two functions** (`:23-31`). Waits and timeouts are separate rules in the statement, and they're separate functions in your code, which is what made the off-by-ones findable.
- **Chained comparison** (`:24`). `(< 0 n 4)` reads like the range it tests.
- **Debugging with small cases.** The calls you added on the example's m3 found the remaining bug, and you moved them out of the file afterwards.

## What to learn next

1. **Compute the facts once.** "Which attempts happen" is the core of both parts. A function that returns exactly those attempts, written once, removes every limit check from the rest of the code.
2. **Sequence functions over manual indexes.** `take`, `split-with`, `take-while`, `map-indexed` and `range` cover most of what a hand-written counter in a `reduce` does.
3. **clj-kondo.** Four days in a row, a local name shadowed a function. A linter catches that before you even run the code.
