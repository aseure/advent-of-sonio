---
name: analyze-solution
description: Senior code review of a single source file, in any language, written to a Markdown file. Use when the user asks to analyze, review or critique a solution file.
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

Reply with the review's path and its two or three most important findings.
