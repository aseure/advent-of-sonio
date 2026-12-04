# Review of `src/aoc/day02/solution.clj`

## Summary

This is a clear step up from day 1. Parsed lines are maps, the regex does the splitting, small functions are composed with `juxt` and `complement`, and part 2 reads as a straight pipeline. I found no outright bug. The main points are a piece of code that works only by accident, `pick-latest` receiving `nil`, and a few leftovers from earlier versions.

Both parts run and print an answer. I had no puzzle statement, so I can't say whether the answers are right, only that the code does what it appears to intend.

## Bugs

None found. One fragile spot is listed under idioms, as point 1.

## Idioms and gotchas

### 1. `pick-latest` works on `nil` by accident (`src/aoc/day02/solution.clj:33-34`, `:38`)

The first time a repo is seen, `update` calls `(pick-latest nil parsed)`. That works only because `(version-key nil)` is `[nil nil nil]`, and `compare` happens to order `nil` before any number. Nothing in the code says the `nil` case is expected, so a later change, such as comparing prereleases or adding arithmetic on the parts, would break it with a `NullPointerException` far from the cause.

Clojure developers make the missing-key case explicit, either inside the function or with `fnil`, which replaces a `nil` argument with a default before calling the function.

Sorting a two-element vector to pick the larger one is also roundabout. `compare` answers that question directly:

```clojure
;; before
(defn- pick-latest [v1 v2]
  (last (sort-by version-key [v1 v2])))

;; after
(defn- pick-latest [current candidate]
  (if (or (nil? current)
          (pos? (compare (version-key candidate) (version-key current))))
    candidate
    current))
```

On equal versions, the "after" version keeps the existing entry, while yours keeps the new one. Both are fine here, because equal versions are interchangeable for a sum.

### 2. `keep` no longer filters anything (`src/aoc/day02/solution.clj:17`)

`keep` drops `nil` results, but `parse-line` never returns `nil` anymore. On a line that doesn't match, the destructured names are `nil` and `parse-long` throws. So `keep` suggests a filtering step that doesn't exist. `map` says what actually happens.

```clojure
;; before
(keep parse-line (str/split-lines input))

;; after
(map parse-line (str/split-lines input))
```

### 3. Destructure in the parameter list (`src/aoc/day02/solution.clj:36-37`)

A `let` whose only job is to destructure a parameter can move into the parameter vector. `:as` keeps the whole map available:

```clojure
;; before
(defn- assoc-latest [acc parsed]
  (let [{:keys [repo]} parsed]
    (update acc repo pick-latest parsed)))

;; after
(defn- assoc-latest [acc {:keys [repo] :as version}]
  (update acc repo pick-latest version))
```

### 4. The `let` around each pipeline is unnecessary (`src/aoc/day02/solution.clj:23-24`, `:44-45`)

`data` is used exactly once, as the start of the pipeline, so threading from the call itself is shorter and just as clear:

```clojure
;; before
(let [data (parse input)]
  (->> data
       (filter prerelease?)
       count))

;; after
(->> (parse input)
     (filter prerelease?)
     count)
```

The `let` was part of the generated placeholder, so this is about the template more than your code.

## Naming and structure

### 1. `parsed`, `v1`, `v2` say little (`src/aoc/day02/solution.clj:33, 36`)

These values are versions. `version` for the element, and `current` and `candidate` for `pick-latest`'s arguments, would tell the reader which argument is the accumulator's value and which is the new one. That's exactly the information you need to reason about the `nil` case above.

### 2. `prerelease?` returns a string, not a boolean (`src/aoc/day02/solution.clj:19-20`)

Defining a predicate as a keyword is neat, and it works in `filter`. By convention, though, a `?` name returns `true` or `false`. Callers may later write `(= true (prerelease? v))`, or print it, and be surprised to get `"rc.1"`. `(comp some? :prerelease)` keeps the point-free style and returns a real boolean. This is a minor nit.

### 3. The comment on line 7 describes a value that never happens (`src/aoc/day02/solution.clj:7`)

It says the prerelease "may be empty", but the regex gives `nil` when there's no prerelease, never `""`. Readers who trust the comment might check `str/blank?` where `nil?` is what matters.

### 4. An unused dependency (`deps.edn`)

`org.clojure/data.json` is still in `deps.edn`, though no namespace requires it anymore. Removing dependencies you don't use keeps startup faster and the dependency list honest.

## What you did well

- **The regex does the parsing.** A single `re-matches`, with an optional non-capturing group wrapping a capture group for the prerelease, destructured with `_` for the full match: this is idiomatic and much sturdier than chains of `split`.
- **Rebinding in the same `let`** (line 13), to convert only the numeric fields. This is a clean way to keep one set of names.
- **Maps for records.** Every function asks for the keys it needs. Compared with day 1's nested vectors, `sum-version` reads like its own definition.
- **`def` for composed functions, `defn-` for functions with bodies.** `version-key` via `juxt` and `stable?` via `complement` are exactly how experienced Clojure developers write these.
- **`reduce` with `update` into a map** for "latest version per repo" is a single pass with no intermediate groups, and it's the standard pattern.
- **Filtering stable versions *before* picking the latest** avoids prerelease ordering altogether, so you never needed the hardest part of semver comparison.

## To learn next

- **`fnil`.** It makes "this function may receive `nil` the first time" explicit, a pattern that comes up with every `update` on a map that starts empty.
- **Comparators.** Writing a `(fn [a b] ...)` that returns a negative number, zero or a positive number, and using it with `sort`, `sort-by` and `reduce`. This is what you'd need if a later puzzle orders prereleases.
- **`transduce`.** `(transduce (map sum-version) + coll)` does the `map` and the sum in one pass, without an intermediate sequence. It's a gentle introduction to transducers, which you've already brushed against with `(map f)` without a collection.
