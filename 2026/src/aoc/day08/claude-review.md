# Review of `src/aoc/day08/solution.clj`

## Summary

Both parts run on your input. Part 1 counts 13 `feat` commits. Part 2 gives `{:major 8, :minor 0, :patch 1}`. I don't have the puzzle text, so I couldn't check them against the accepted answers.

The design of part 2 is right: group the commits by release, decide one bump per release with `some`, then fold the bumps into a version with `reduce`. `version-bump` reads exactly like the rules, and `version-reducer` resets the lower numbers on each bump.

But the grouping step has two bugs. On your input they happen to cancel out, so part 2 gives the right version. On the example from the puzzle statement, part 2 gives `2.1.0` where the rules give `2.0.0`.

## Bugs

### 1. `release?` is called on groups, not on lines (`src/aoc/day08/solution.clj:53`)

`partition-by` returns a sequence of *groups*: each element is a list of lines. So `(filter (complement release?))` passes a list to `release?`, which destructures it with `{:keys [kind]}`, a map pattern.

Clojure doesn't reject this. Since 1.11, map destructuring on a sequence treats it as keyword arguments, and the result depends on the length of the list:

- a list of one map is treated as that map, so a single `=== release` line is recognised;
- a list of two maps becomes a map *keyed by* the first map, so `:kind` is `nil`, and two consecutive releases are **kept** as if they were a group of commits;
- a list of three maps takes the last map as trailing options, so three consecutive releases are recognised again.

Your input has seven runs of two consecutive releases and one run of three. Each run of two becomes one extra "release" with no commits, so one patch bump, which happens to be the right count for one empty release. The run of three is dropped, so its two empty releases bump nothing. That's two missing patch bumps, but a later major bump resets the patch number, so the final version doesn't show it. On `feat: a`, three `=== release` lines, then `fix: b` and `=== release`, your code gives `1.1.1` where the rules give `1.1.3`.

Hint: evaluate `(partition-by release? (parse input))` in the REPL and look at what each element is, then at what `release?` receives. Then ask how many releases a run of `=== release` lines contains, and how many commit groups `partition-by` gives you for them.

### 2. Commits after the last release are counted as a release (`src/aoc/day08/solution.clj:51-53`)

`partition-by` doesn't know that a group of commits needs a `=== release` line *after* it to be released. If the input ends with commits, that last group is bumped like the others. Your input ends with `=== release`, so the answer isn't affected. But the example in the puzzle statement ends with `feat: dark mode`, and on that example part 2 gives `2.1.0` instead of `2.0.0`.

Hint: what tells you that a group of commits has been released? Think of the release line as the event that closes the group of commits seen so far, rather than as a separator.

### 3. `part2` returns a map (`src/aoc/day08/solution.clj:56`)

The answer is a version, probably written `8.0.1`. Check the format the puzzle expects and return that, not the accumulator.

## Idioms and gotchas

### 1. `version-bump` the parameter shadows `version-bump` the function (`src/aoc/day08/solution.clj:43`)

Inside `version-reducer`, `version-bump` is the keyword passed in, not the function defined on line 37. It works because the function isn't called there, but it's the same trap as `mod` on day 7: anyone who later calls `(version-bump commits)` inside that function gets "Keyword cannot be cast to IFn". `bump` or `kind` avoids it.

### 2. `(= true breaking)` (`src/aoc/day08/solution.clj:35`)

`breaking` is already a boolean, so `(= true breaking)` is just `breaking`. And the `:kind` check isn't needed: a release map has no `:breaking` key, so `(:breaking release)` is `nil`, which is already falsey. Both `breaking?` and `feat?` can shrink to a single lookup:

```clojure
;; before
(defn- breaking? [{:keys [kind breaking]}]
  (and (= :commit kind) (= true breaking)))

;; after
(defn- breaking? [entry]
  (:breaking entry))
```

With the `cond->` approach you asked about, storing `:breaking? true` only when there's a bang, you don't need a `breaking?` function at all: `(some :breaking? commits)`.

### 3. A version is three positions, not three names (`src/aoc/day08/solution.clj:44-48`)

The map works, but a vector `[major minor patch]` is the usual representation. Destructuring by position stays short, and `(str/join "." v)` formats it directly:

```clojure
;; before
:minor {:major major :minor (inc minor) :patch 0}

;; after
:minor [major (inc minor) 0]
```

### 4. Merge lines stay in the data as `nil` (`src/aoc/day08/solution.clj:21`)

`parse-line` returns `nil` for merge commits, and `map` keeps those `nil`s. Every predicate downstream has to cope with `nil`, which they do by luck of destructuring. `keep` instead of `map` drops them once, at the source.

## Naming and structure

### 1. `version-reducer` and `acc` (`src/aoc/day08/solution.clj:43-44`)

The name says how the function is used, not what it does. It applies one bump to a version, so `bump` or `apply-bump` reads better at the call site: `(reduce bump start-version bumps)`. And `acc` can be destructured straight in the parameter list, as `[{:keys [major minor patch]} kind]`, which removes the `let`.

### 2. `:breaking` without `?` (`src/aoc/day08/solution.clj:17`)

Boolean keys commonly end in `?` in Clojure, as in `:breaking?`, like predicate functions. Then `(:breaking? commit)` reads as a question.

## What is done well

- **`version-bump`** (`:37-41`). `cond` with `some`, in priority order, is a direct transcription of the rules. "If any" is exactly what `some` expresses.
- **Resets on each bump** (`:46-48`). A minor bump sets the patch to 0, and a major bump resets both. That's the semver rule, and it's easy to forget.
- **`case` without a default** (`:45`). An unknown bump kind throws straight away.
- **Small, named pieces.** `parse-line`, `feat?`, `release?`, `version-bump` and the reducer are each a few lines with one job, and `part2` reads as the sequence of steps.
- **Explicit `start-version`** (`:55`). The starting point is named and visible instead of buried in the `reduce` call.

## What to learn next

1. **Look at intermediate data in the REPL.** Both bugs come from assuming the shape of `partition-by`'s output instead of looking at it. Evaluating each step of a `->>` pipeline on its own, before writing the next step, is the main way Clojure developers catch this.
2. **Map destructuring on sequences.** Know that `{:keys [...]}` on a list doesn't fail but treats it as keyword arguments, so a type mismatch can return plausible values instead of an error.
3. **`reduce` with a richer accumulator.** When a line changes how the following lines are interpreted, like a release closing the commits before it, a `reduce` whose accumulator holds "what's done" and "what's pending" expresses it directly.
