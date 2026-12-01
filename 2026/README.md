# Advent of Sonio 2026

Solutions in Clojure, Advent of Code style: one namespace per day, two parts per day.

## Setup

Tool versions live in `.tool-versions` (Java 25, Clojure CLI 1.12) and are managed by [mise](https://mise.jdx.dev):

```sh
mise trust
mise install
```

## Layout

```
deps.edn             Clojure 1.12 + a :run alias
src/aoc/core.clj     Runner: picks the day namespace and feeds it the input
src/aoc/input.clj    Reads inputs/dayNN.txt
src/aoc/dayNN.clj    Your code: parse, part1, part2
inputs/dayNN.txt     Paste each day's puzzle input here
```

Each `src/aoc/dayNN.clj` gets the whole input file as a string. `part1` and `part2` return the answer, and the runner prints it.

## Running a day

```sh
clojure -M:run <day> <part> [input-file]
```

When you leave out `input-file`, the runner reads `inputs/dayNN.txt`. Pass a path to run against something else, such as the example from the puzzle text.

| Day | Part 1                   | Part 2                   |
|-----|--------------------------|--------------------------|
| 01  | `clojure -M:run 1 1`     | `clojure -M:run 1 2`     |
| 02  | `clojure -M:run 2 1`     | `clojure -M:run 2 2`     |
| 03  | `clojure -M:run 3 1`     | `clojure -M:run 3 2`     |
| 04  | `clojure -M:run 4 1`     | `clojure -M:run 4 2`     |
| 05  | `clojure -M:run 5 1`     | `clojure -M:run 5 2`     |
| 06  | `clojure -M:run 6 1`     | `clojure -M:run 6 2`     |
| 07  | `clojure -M:run 7 1`     | `clojure -M:run 7 2`     |
| 08  | `clojure -M:run 8 1`     | `clojure -M:run 8 2`     |
| 09  | `clojure -M:run 9 1`     | `clojure -M:run 9 2`     |
| 10  | `clojure -M:run 10 1`    | `clojure -M:run 10 2`    |
| 11  | `clojure -M:run 11 1`    | `clojure -M:run 11 2`    |
| 12  | `clojure -M:run 12 1`    | `clojure -M:run 12 2`    |
| 13  | `clojure -M:run 13 1`    | `clojure -M:run 13 2`    |
| 14  | `clojure -M:run 14 1`    | `clojure -M:run 14 2`    |
| 15  | `clojure -M:run 15 1`    | `clojure -M:run 15 2`    |
| 16  | `clojure -M:run 16 1`    | `clojure -M:run 16 2`    |
| 17  | `clojure -M:run 17 1`    | `clojure -M:run 17 2`    |
| 18  | `clojure -M:run 18 1`    | `clojure -M:run 18 2`    |
| 19  | `clojure -M:run 19 1`    | `clojure -M:run 19 2`    |
| 20  | `clojure -M:run 20 1`    | `clojure -M:run 20 2`    |
| 21  | `clojure -M:run 21 1`    | `clojure -M:run 21 2`    |
| 22  | `clojure -M:run 22 1`    | `clojure -M:run 22 2`    |
| 23  | `clojure -M:run 23 1`    | `clojure -M:run 23 2`    |
| 24  | `clojure -M:run 24 1`    | `clojure -M:run 24 2`    |
| 25  | `clojure -M:run 25 1`    | `clojure -M:run 25 2`    |

Running against an example input:

```sh
clojure -M:run 1 1 inputs/day01-example.txt
```

## Code review

In Claude Code, `/analyze-solution src/aoc/day01.clj` writes a senior-style review of that file to `reviews/day01.clj.md`.

## REPL

```sh
clj
```

```clojure
(require '[aoc.day01 :as d] '[aoc.input :as in] :reload)
(d/part1 (in/read-input 1))
```
