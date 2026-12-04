---
name: claude-review
description: Senior code review of a single source file, in any language, written to a Markdown file, plus a rewrite of the same solution as a proficient developer would write it. Use when the user asks to analyze, review or critique a solution file.
argument-hint: <path/to/source-file>
---

# Claude review

Review the file at `$ARGUMENTS` as a senior developer fluent in its language would review a newcomer's code, then write the review to `claude-review.md` in the same directory, overwriting any previous one. For `src/aoc/dayXX/solution.clj`, that's `src/aoc/dayXX/claude-review.md`. If no path is given, ask for it.

Read the file and whatever project code it depends on. Cover:

- **Bugs**: what the code actually does versus what was intended.
- **Idioms and gotchas** of the language: standard library functions it reimplements, the wrong data structure, common traps.
- **Naming and structure**: misleading names, functions doing too much, duplication.
- **What is done well**, specifically.
- **What to learn next**: one to three concepts this code shows the author does not know yet.

Rules:

- For bugs, point at the line, explain the cause and give a hint. Do not write the fix; the author is learning.
- For working code, short before/after snippets of a more idiomatic form are welcome.
- Reference findings as `path:LINE`, and explain why each one matters to developers in that language.
- Report only what is worth reporting; do not pad.

## Proficient rewrite

After the review, write the whole solution again as a proficient developer in that language would write it, next to the reviewed file, overwriting any previous one:

- Name it `claude.clj` in the same directory. For `src/aoc/dayXX/solution.clj`, that's `src/aoc/dayXX/claude.clj`, with namespace `aoc.dayXX.claude`.
- Keep the same public entry points (`input`, `parse`, `part1`, `part2`) and signatures, so each part can be called the same way. Load `input` the same way the reviewed file does, from `(io/resource "aoc/dayXX/input.txt")`, and end the file with the same `(comment (part1 input) (part2 input))` block.
- Rewrite from the intent, not line by line: pick the data representation, standard library functions and structure an expert would choose. Apply the review's suggestions, but don't stop at them.
- Make it free of the language's usual warnings, such as reflection warnings in Clojure.
- Do not add comments.

Then check it. Run every part of both the reviewed file and the rewrite on the day's input (`src/aoc/dayXX/input.txt`), plus the puzzle's example when you have it. In Clojure, call the functions from `clojure -M -e`, for example:

```sh
clojure -M -e "(require 'aoc.dayXX.solution 'aoc.dayXX.claude)
               (doseq [ns '[aoc.dayXX.solution aoc.dayXX.claude] part '[part1 part2]]
                 (println ns part ((ns-resolve ns part) @(ns-resolve ns 'input))))"
```

The answers must match. If they don't, find out why before replying:

- If the rewrite is wrong, fix it.
- If the reviewed file is wrong, the rewrite keeps the correct behaviour. Note that this rewrite contains the fix the review held back.

## Reply

Reply with the paths of the review and the rewrite, the review's two or three most important findings, and whether the rewrite's answers match the reviewed file's. If the rewrite contains a fix for a bug the review found, warn that opening it gives the fix away.
