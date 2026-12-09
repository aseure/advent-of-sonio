# Review of `src/aoc/day05/solution.clj`

## Summary

Both parts run on your input. Part 1 gives `217150.0`, the total CPU in millicores. Part 2 gives `{:node "ip-10-0-138-138-3", :mem 8.589934592E9}`. I couldn't check them against the puzzle's example or the accepted answers, because I don't have the puzzle text.

The best idea in this file is the `units` table. It turns "what does a suffix mean" into data, and `parse-quantity` reads it for any resource. The problem is that `part1` doesn't use it: CPU is parsed twice, by two different mechanisms. Part 2 also has a real issue. Its answer depends on the order of the input lines, because the maximum is tied.

## Bugs

### 1. Part 2's maximum is a three-way tie, and `max-key` picks one silently (`src/aoc/day05/solution.clj:45`)

Three pods request `mem=8Gi`, the largest value in the input. They are on three different nodes: lines 139, 143 and 197 of `input.txt`. When several items share the max, `max-key` returns the *last* one it sees. So the answer is `ip-10-0-138-138-3` only because that pod comes after the other two in the file. Shuffle the lines and you get a different node.

Hint: reread the puzzle for what it actually asks. Is it the node of the biggest single pod, the node with the most memory in total, or something else? If it's the biggest pod, check whether the puzzle says how to break ties. Whatever the rule turns out to be, the code should state it rather than inherit it from `max-key`. The day 4 review has a tie-break written out explicitly, which is the pattern to follow.

The same line returns a whole row, `{:node … :mem …}`, rather than an answer. Decide which field the puzzle wants and return only that.

## Idioms and gotchas

### 1. CPU is parsed twice (`src/aoc/day05/solution.clj:7-12`, `:20-22`)

`parse-cpu` has its own two regexes and its own `* 1000`. The `:cpu` entry of `units` encodes the same rule as data. Today they agree, but they are two definitions of "the CPU of a line", and a fix to one won't reach the other. `(parse-quantity line :cpu)` already does everything `parse-cpu` does, so `parse-cpu` can go:

```clojure
;; before
(map parse-cpu)
(map :cpu)

;; after
(map #(parse-quantity % :cpu))
```

`parse-cpu` also wraps its result in `{:cpu cpu}`, which `part1` unwraps right away with `(map :cpu)` (`:16-17`). A map that is built only to be taken apart on the next line is a sign that the function returns the wrong shape.

### 2. Parse each line once, into a map (`src/aoc/day05/solution.clj:14-18`, `:40-44`)

Each part goes back to the raw strings and picks out what it needs. `part1` runs `parse-cpu`. `part2` runs `parse-node`, then builds the regex for `mem` again. The day 1 and day 4 reviews made this same point, so it's worth turning into a habit now: write a `parse` that turns every line into `{:pod … :node … :cpu … :mem …}`, and let each part be a short pipeline over those maps. The README's layout also expects a `parse` function in each solution.

The lines have a fixed shape (`<pod> <node> cpu=<qty> mem=<qty>`, all 300 of them), so a single `re-matches` with one group per field can parse a whole line in one go.

### 3. `re-pattern` on every call (`src/aoc/day05/solution.clj:31`)

`parse-quantity` builds and compiles a new regex each time it runs, once per line per resource. Regex literals like `#"…"` are compiled once, when the code loads. `re-pattern` compiles every time it's called. At 300 lines you won't notice, but in Clojure it's normal to build a pattern once and keep it in a `def`. Point 2 makes this go away anyway.

### 4. The part 1 answer is a double (`src/aoc/day05/solution.clj:18`)

`parse-double` makes every quantity a double, so the sum prints as `217150.0`. Puzzles expect an integer, and a double sum can pick up rounding error. You're safe here, because `0.25`, `0.5` and `1.5` are exact in binary. Millicores are whole numbers by definition, so turn the total into a `long` at the end, with `Math/round` rather than `long`, which truncates.

### 5. A trailing `_` in destructuring (`src/aoc/day05/solution.clj:37`)

`[_ node _]` can be `[_ node]`. Sequential destructuring ignores whatever comes after the names you list. With point 2, `parse-node` disappears anyway.

## Naming and structure

### 1. `units` holds conversion factors, not units (`src/aoc/day05/solution.clj:20`)

Each value is the number to multiply by to get millicores or bytes. A name like `scale` or `->base-unit` says that. It's a small point, but `units` reads as if it were the list of allowed suffixes.

### 2. The file reads in the order you wrote it

`parse-cpu`, `part1`, then the general `units` and `parse-quantity`, then `part2`. That's the history of the solution, not its structure. Once part 1 uses `parse-quantity` (idiom 1), put all the parsing at the top and the two parts at the bottom.

## What is done well

- **The `units` table** (`:20-28`). Moving the suffix rules into data, so that a new resource or unit is one more map entry instead of more code, is exactly how Clojure developers like to handle this kind of problem.
- **`some->>` to reject unknown units** (`:33-34`). If the suffix isn't in the table, `get-in` returns `nil` and the whole expression is `nil`, rather than a wrong number. That's a careful choice.
- **An end-of-value check in the regex** (`:31`). `(?:\s|$)` stops `cpu=3.3.3` from being read as `3.3`.
- **`condp` with `:>>`** (`:8-11`). Even though `parse-cpu` is now redundant, passing the match result straight to the handler function is an idiomatic use of `condp` that many developers don't know.
- **`max-key` with a keyword** (`:45`). The right tool for "the item with the largest field", once the tie is handled.

## What to learn next

1. **Parse once into data.** This is the third review that finds it. A `parse` that returns one map per line makes every part shorter and puts each format rule in one place.
2. **How `max-key` and `min-key` resolve ties.** The last of several equal values wins. Know when that matters, and how to sort by a compound key with `juxt` when you need a specific tie-break.
3. **Clojure's number types.** `parse-double`, `parse-long`, `long` versus `Math/round`, and when a double result is a problem. Answers that print as `217150.0` are an early sign.
