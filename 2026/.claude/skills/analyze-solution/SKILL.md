---
name: analyze-solution
description: Senior code review of a single source file, in any language, written to a Markdown file, plus a rewrite of the same solution as a proficient developer would write it. Use when the user asks to analyze, review or critique a solution file.
argument-hint: <path/to/source-file>
---

# Analyze solution

Review the file at `$ARGUMENTS` as a senior developer fluent in its language would review a newcomer's code, then write the review to `reviews/<file-name>.md`, overwriting any previous one. If no path is given, ask for it.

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

- Name it after the reviewed file with a `_pro` suffix. For Clojure, `src/aoc/dayXX.clj` becomes `src/aoc/dayXX_pro.clj`, with namespace `aoc.dayXX-pro`.
- Keep the same public entry points (`parse`, `part1`, `part2`) and signatures, so each part can be called the same way.
- Rewrite from the intent, not line by line: pick the data representation, standard library functions and structure an expert would choose. Apply the review's suggestions, but don't stop at them.
- Make it free of the language's usual warnings, such as reflection warnings in Clojure.
- Do not add comments.

Then check it. Run every part of both the reviewed file and the rewrite on the day's input (`inputs/dayXX.txt`), plus the puzzle's example when you have it. In Clojure, call the functions from `clojure -M -e`, because `clojure -M:run` only resolves `aoc.dayXX`. The answers must match. If they don't, find out why before replying:

- If the rewrite is wrong, fix it.
- If the reviewed file is wrong, the rewrite keeps the correct behaviour. Note that this rewrite contains the fix the review held back.

## Reply

Reply with the paths of the review and the rewrite, the review's two or three most important findings, and whether the rewrite's answers match the reviewed file's. If the rewrite contains a fix for a bug the review found, warn that opening it gives the fix away.
