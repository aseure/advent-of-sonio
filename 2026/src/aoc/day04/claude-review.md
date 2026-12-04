# Review of `src/aoc/day04/solution.clj`

## Summary

Both parts run, and nothing in the code looks wrong. On your input, part 1 gives 400 receipts and part 2 gives `2026/12/02/08`. I couldn't compare them with the puzzle's example or the accepted answers, because I don't have the puzzle text.

`part2` deserves credit. It handles the two subtle parts of the question correctly: 127 receipts appear in more than one hour, and `first sort` picks the earliest. And the tie-break on the earliest hour is written out explicitly rather than left to luck, even though this input has no tie (only one hour reaches 16).

What's left is mostly structure. The two parts read the same path in two different ways, `parse` does only half the parsing, and `part2` nests `->>` inside `->` to fit `update-vals`.

## Bugs

None found.

## Idioms and gotchas

### 1. The two parts parse the path in two different ways (`src/aoc/day04/solution.clj:20-21`, `:28`)

`part1` splits each line on `/` and takes index 5. `part2` matches it against `line-re`. They agree today, but they are two definitions of "the receipt of a line". A change in the input format would need fixing in two places, and nothing guarantees both would be fixed the same way. Index 5 is also a magic number: the reader has to count the path segments to know it means the receipt.

Clojure code usually parses each line into a map once, then has every part work on those maps. You already wrote that function: `parse-key`. Make `parse` call it, and `part1` becomes a projection of that data:

```clojure
;; before
(defn parse [input]
  (str/split-lines input))

;; after
(defn parse [input]
  (map parse-key (str/split-lines input)))
```

`part1` then only needs `:receipt`, `distinct` and `count`. The same advice came up in the day 1 review, point 5 of "Naming and structure": it's worth making a habit.

### 2. The `7` in `str/split` (`src/aoc/day04/solution.clj:20`)

The limit tells `str/split` to stop after 7 pieces. Every line has exactly 7, so the limit does nothing here, but a reader will wonder why it's there. Once `part1` uses the parsed maps (point 1), this line goes away anyway.

### 3. The `let` around `part1`'s pipeline is unnecessary (`src/aoc/day04/solution.clj:18-19`)

The same as in the day 2 review: `data` is used once, right away, so it can be the head of the `->>`.

```clojure
;; before
(let [data (parse input)]
  (->> data
       ...))

;; after
(->> (parse input)
     ...)
```

### 4. `->>` inside `->` to fit `update-vals` (`src/aoc/day04/solution.clj:27-30`)

It works, and switching macros is a legitimate trick, but the nesting reads inside out: the reader has to see that `->>` runs first and that its result becomes the first argument of `update-vals`. Two small, named functions are clearer:

```clojure
(defn- first-seen-hour [uploads]
  (first (sort (map :time-prefix uploads))))

(defn- receipt->first-hour [uploads]
  (update-vals (group-by :receipt uploads) first-seen-hour))
```

`part2` then becomes a single `->>`: parse, `receipt->first-hour`, `vals`, `frequencies`, pick the winner.

### 5. Picking the winner with one sort (`src/aoc/day04/solution.clj:31-37`)

Your version is correct and easy to follow: find the top count, keep the hours with that count, take the earliest. A common shortcut is to sort once on both criteria, with `juxt` building a compound key:

```clojure
(->> counts
     (sort-by (juxt (comp - val) key))
     ffirst)
```

The vectors compare element by element: highest count first (because of the negation), then the earliest hour. `ffirst` is `(first (first ...))`, which gets the key of the first entry. Both forms are fine. The one-sort version saves computing `top` and scanning `counts` twice.

## Naming and structure

### 1. `parse-key` returns a parsed line, not a key (`src/aoc/day04/solution.clj:13`)

It returns a map with two fields. `parse-line`, the name you used on day 3, says what it does.

### 2. Is it a date or an hour? (`src/aoc/day04/solution.clj:26`, `:11`)

The values are `YYYY/MM/DD/HH`, so they're hours, but the map is called `receipt->date` and the field is `:time-prefix`. Pick one name that says what the value is, such as `:hour`, and use it everywhere. Three names for one concept make the reader wonder whether they're three different things.

The `receipt->date` naming style itself is very good. An arrow-named map says what it maps from and to, and Clojure developers use it a lot.

## What is done well

- **Regex destructuring** (`src/aoc/day04/solution.clj:14`). `re-matches` returns the match and then the groups, and `[_ time-prefix receipt]` names exactly what you need.
- **Sorting strings to sort times** (`:30`). The prefixes are zero-padded, so alphabetical order is time order. You relied on that instead of parsing dates, which is simpler and correct.
- **`frequencies`** (`:31`) instead of `group-by` plus `count`. It's the right tool for counting values.
- **An explicit tie-break** (`:34-35`). You thought about ties before they happened, and the code states the rule.
- **A private regex in a `def`** (`:10-11`). The pattern is compiled once, and its name documents it.

## What to learn next

1. **Parse once into data.** Turn each line into a map in `parse`, so that every part becomes a short pipeline over plain maps. This review and the day 1 review both found code that would get simpler that way.
2. **Compound sort keys with `juxt`.** Sorting by several criteria at once, including reversing one of them, replaces most of the hand-written "filter the max, then sort" sequences.
3. **`ffirst`, `max-key`, `min-key`** and the other small `clojure.core` helpers. Learn how `max-key` and `min-key` resolve ties (the last of several equal values wins), which is why they don't fit this tie-break.
