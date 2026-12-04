# Advent of Sonio 2026

Solutions in Clojure, Advent of Code style: one directory per day, two parts per day, run from the REPL.

## Setup

Tool versions live in `.tool-versions` (Java 25, Clojure CLI 1.12) and are managed by [mise](https://mise.jdx.dev):

```sh
mise trust
mise install
```

## Layout

```
deps.edn                        Clojure 1.12
src/aoc/dayNN/solution.clj      Your code: input, parse, part1, part2 (ns aoc.dayNN.solution)
src/aoc/dayNN/input.txt         Paste the day's puzzle input here
src/aoc/dayNN/claude-review.md  Claude's review of solution.clj
src/aoc/dayNN/claude.clj        Claude's rewrite of the solution (ns aoc.dayNN.claude)
```

Each `solution.clj` starts by loading its own input from the classpath:

```clojure
(def input (slurp (io/resource "aoc/dayNN/input.txt")))
```

`part1` and `part2` take the input as a string argument and return the answer, so you can also call them on the example from the puzzle text.

## Running a day

Start an nREPL from the project root, or let Conjure start one when you open a `.clj` file:

```sh
clojure -M:nrepl
```

The `:nrepl` alias comes from `~/.clojure/deps.edn`. Then, in the day's `solution.clj`, evaluate the buffer and the forms in the `comment` block at the bottom:

```clojure
(comment
  (part1 input)
  (part2 input))
```

Wrap a call in `time` to see how long it takes, and pass a string to run against the example:

```clojure
(time (part2 input))
(part1 "line 1\nline 2")
```

Without a REPL:

```sh
clojure -M -e "(require 'aoc.day01.solution) (aoc.day01.solution/part1 aoc.day01.solution/input)"
```

## Code review

In Claude Code, `/claude-review src/aoc/day01/solution.clj` writes a senior-style review of that file to `src/aoc/day01/claude-review.md`, and a rewrite to `src/aoc/day01/claude.clj`.
