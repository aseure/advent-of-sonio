# Review of `src/aoc/day03/solution.clj`

## Summary

Both parts are correct. On the puzzle's example they give 3 and 2, the expected answers. On your input, part 1 gives 313, the accepted answer, and part 2 gives 177. The pipeline in `part1` and `part2` is now a clean `->>` with one `comp` doing the per-door work, and `dedup-by-buggy` is a textbook two-value `reduce`.

What's left is mostly structure and Java interop: `part1` and `part2` are copies of each other, `in-window` uses reflection, and the `import` and the formatter can both be simpler.

## Bugs

None found. Both parts match the example, part 1 matches the accepted answer, and the input never crosses midnight, so comparing `toSecondOfDay` values is safe.

## Idioms and gotchas

### 1. `in-window` goes through reflection (`src/aoc/day03/solution.clj:18-19`)

Run with `*warn-on-reflection*` enabled and Clojure warns twice about line 19:

```
Reflection warning, src/aoc/day03/solution.clj:19:9 - reference to field toSecondOfDay can't be resolved.
```

Clojure doesn't know `t1` and `t2` are `LocalTime`s, so every `.toSecondOfDay` call looks up the method at runtime. That's tens of times slower than a direct call. It doesn't matter for 600 lines, but it will in later puzzles with hot loops. Clojure developers usually turn the warning on for the whole project and fix each one with a type hint:

```clojure
;; before
(defn- in-window [t1 t2]
  (< (- (.toSecondOfDay t2) (.toSecondOfDay t1)) 5))

;; after
(defn- in-window? [^LocalTime t1 ^LocalTime t2]
  (< (- (.toSecondOfDay t2) (.toSecondOfDay t1)) 5))
```

You can enable the warning by adding `(set! *warn-on-reflection* true)` right after the `ns` form, or for every namespace through a `:jvm-opts` or `-e` in the `deps.edn` alias.

### 2. `import` belongs in the `ns` form (`src/aoc/day03/solution.clj:1-8`)

A top-level `(import ...)` with quoted lists works, but the idiomatic form is an `:import` clause in `ns`, next to `:require`. Readers look for a namespace's dependencies there, and tools such as clj-kondo and cljfmt understand it:

```clojure
;; before
(ns aoc.day03.solution
  (:require [clojure.string :as str]))

(import '(java.time LocalTime)
        '(java.time.format DateTimeFormatter))

;; after
(ns aoc.day03.solution
  (:require [clojure.string :as str])
  (:import (java.time LocalTime)))
```

### 3. The custom formatter isn't needed (`src/aoc/day03/solution.clj:10-12`)

`LocalTime/parse` with no formatter uses ISO-8601, which already accepts `HH:mm:ss`: `(LocalTime/parse "07:05:47")` returns `07:05:47`. Your version also builds a new `DateTimeFormatter` on every line. If you ever do need a custom pattern, build it once with `def`. Here the whole function collapses to `(LocalTime/parse ts)`, and the `DateTimeFormatter` import goes away.

### 4. `sort` re-sorts sorted data (`src/aoc/day03/solution.clj:37`, `:54`)

The statement says the log is sorted by time, and `group-by` keeps the input order within each group. The `sort` is harmless, but a reader will wonder what disorder it guards against. Remove it, or keep it deliberately if you don't want to rely on the input order.

### 5. `dedup-by-buggy` doesn't need an accumulator (`src/aoc/day03/solution.clj:40-48`)

Your `reduce` is correct, and carrying two values in the accumulator is a pattern worth knowing. Still, in the buggy rule each decision depends only on two consecutive timestamps, never on earlier decisions. That makes it a pairwise filter, and `partition` with a step of 1 expresses exactly that:

```clojure
;; after
(defn- accepted-buggy [times]
  (cons (first times)
        (->> (partition 2 1 times)
             (remove (fn [[prev ts]] (in-window? prev ts)))
             (map second))))
```

The first timestamp has no predecessor, so it is always accepted. This version assumes `times` isn't empty, which is safe because `group-by` never produces an empty group.

Part 1 really does need the `reduce`: whether a command is accepted depends on which earlier commands were accepted. The two shapes of code reflect a real difference between the two rules.

## Naming and structure

### 1. `part1` and `part2` are copies (`src/aoc/day03/solution.clj:33-38`, `:50-55`)

The two bodies are identical except for the dedup function. Move the pipeline into a function that takes the filter as an argument, and both parts become one-liners:

```clojure
(defn- count-accepted [accept input]
  (->> (parse input)
       (group-by :door)
       vals
       (map (comp count accept (partial map :ts)))
       (reduce +)))

(defn part1 [input] (count-accepted accepted input))
(defn part2 [input] (count-accepted accepted-buggy input))
```

That makes it obvious the cooldown rule is the only thing the two parts disagree on.

### 2. `dedup-by` suggests an API it doesn't have (`src/aoc/day03/solution.clj:21`)

In `clojure.core`, a `-by` suffix (`sort-by`, `group-by`, `distinct-by` in some libraries) means "takes a key function". `dedup-by` takes only a collection, so the name misleads. These functions don't remove duplicates either: they apply a cooldown. Names such as `accepted` and `accepted-buggy` say what you get back.

### 3. `in-window` is a predicate without `?` (`src/aoc/day03/solution.clj:18`)

By convention, a function returning a boolean ends in `?`. `in-window?`, or the more specific `in-cooldown?`, tells the reader at the call site that it's a test.

### 4. The magic number 5 (`src/aoc/day03/solution.clj:19`)

The cooldown is the central rule of the puzzle. `(def ^:private cooldown-seconds 5)` gives it a name and a single place to change.

### 5. Public versus private is inconsistent (`src/aoc/day03/solution.clj:14`)

`parse-line` is public while the other helpers are `defn-`. Make it private too, unless another namespace or a REPL session needs it.

## What you did well

- **One `comp` per door.** `(comp count dedup-by sort (partial map :ts))` reads as a single per-group transformation, and taking `vals` before mapping avoids the `update-vals` and `#(...)` contortions of earlier versions.
- **Destructuring in the `reduce` function's parameters** (`[[accepted prev] ts]`) with a matching `[[] nil]` initial value: this is exactly how two-value accumulators are written in Clojure.
- **`(and prev ...)` for the first step** uses `nil` being falsy instead of a separate `if` branch, which is concise and idiomatic.
- **`peek` on a vector** to read the last accepted timestamp is the right function. `last` would walk the whole vector each time.
- **`str/split` with a limit of 2** stops after the first space, so a door name with spaces would stay intact.
- **Using `java.time`** rather than parsing the time by hand: reaching for Java interop when the JDK already solves a problem is a real Clojure strength.

## To learn next

- **`*warn-on-reflection*` and type hints.** Turn it on once and you'll learn which interop calls are slow, and how a `^LocalTime` hint fixes them.
- **`partition` and `partition-all`** with a step argument, for "look at consecutive pairs" problems. They come up constantly in puzzles over sorted logs.
- **Passing behaviour as an argument.** You already do it with `comp` and `partial`. Taking a function parameter, as in `count-accepted` above, is how you remove duplication between parts without `if`s on a flag.
