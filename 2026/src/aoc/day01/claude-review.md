# Review of `src/aoc/day01/solution.clj`

## Summary

This is a solid first solution. The functions are small and well named, private helpers are marked with `defn-`, and part 2 uses a set of `[group block]` keys for the lookup, which is exactly what an experienced Clojure developer would do. One real bug is left in `private-data-tag?`, and the main structural improvement would be representing a parsed line as a map rather than nested positional vectors.

The review is based on the code only. I didn't run it, and I didn't check it against the puzzle input.

## Bugs

### 1. The data-tag threshold is a decimal number (`src/aoc/day01/solution.clj:49`)

`(>= element 1000)` compares against one thousand in **decimal**. The puzzle's `1000` is a hex element number, like everything else in a tag. So the code treats elements between decimal 1000 and the puzzle's threshold as data tags when they aren't. They fall in a block that no creator can reserve, so they all get counted as orphans and inflate the answer.

The example input contains no element in that range, which is why it still gives `2`. The real input may well contain some.

**Hint:** compare how you wrote the bounds on line 36.

### 2. Lines with fewer than three fields crash (`src/aoc/day01/solution.clj:20-22`)

`nth` throws `IndexOutOfBoundsException` when the index doesn't exist. A tag with an empty value, such as `(0009,0010) LO`, or a blank line in the middle of the input, would stop the whole run. This may never happen with your input, but it's a common Clojure trap: `nth` without a default throws, while destructuring binds `nil`.

**Hint:** see idiom 1 below.

## Idioms and gotchas

### 1. Destructure the split result instead of using `nth` (`src/aoc/day01/solution.clj:19-22`)

Destructuring is the idiomatic way to name positions. It's also safe on short input, and the optional limit on `str/split` keeps a value that contains spaces in one piece. Right now, `"SONIO MEDICAL"` would be cut to `"SONIO"`.

```clojure
;; before
(let [splits (str/split line #" ")
      tag (nth splits 0)
      vr (nth splits 1)
      value (nth splits 2)]
  ...)

;; after
(let [[tag vr value] (str/split line #" " 3)]
  ...)
```

### 2. Combine predicates with `every-pred` (`src/aoc/day01/solution.clj:38-40`)

`(and (p x) (q x))` wrapped in a function is exactly what `every-pred` builds for you.

```clojure
;; before
(defn- creator-tag? [parsed]
  (and (private-tag? parsed)
       (reserved-block-tag? parsed)))

;; after
(def ^:private creator-tag? (every-pred private-tag? reserved-block-tag?))
```

The `defn-` version is perfectly fine too. This is about knowing the tool exists.

### 3. Avoid an immediately called anonymous function inside a predicate (`src/aoc/day01/solution.clj:49`)

`((fn [[[_ element] _ _]] ...) parsed)` makes the reader decode a call of a function on the spot. You already wrote the right pattern on lines 35-36 with `reserved-block-tag?`: a small named predicate. Do the same for the data-tag check, and `private-data-tag?` will read like `creator-tag?`, which would also let you use `every-pred` for it.

### 4. Trailing `_` in destructuring is unnecessary (`src/aoc/day01/solution.clj:25, 35, 43, 52`)

Destructuring ignores positions you don't name, so `[[[group _] _ _]]` can be `[[[group]]]`. You only need `_` to skip a position *before* one you use, as in `[[_ element]]`.

### 5. `range` shadows `clojure.core/range` (`src/aoc/day01/solution.clj:44, 53`)

It works, but inside those functions `range` no longer means the core function, which surprises readers and makes linters like clj-kondo warn. The puzzle calls it a block, and `block` would be a better name anyway.

### 6. Simpler regex for removing parentheses (`src/aoc/day01/solution.clj:14`)

A character class says "any of these characters" more directly than an alternation:

```clojure
;; before
(str/replace tag #"\(|\)" "")

;; after
(str/replace tag #"[()]" "")
```

## Naming and structure

### 1. Parsed lines as positional vectors (`src/aoc/day01/solution.clj:23`)

`[[group element] vr value]` forces every function to destructure three levels deep by position. This is what makes `[[[_ element] _ _]]` hard to read and easy to get wrong. A map makes each consumer state only what it needs:

```clojure
;; parse-dicom-line returns
{:group 9 :element 0x1001 :vr "DS" :value "1.5"}

;; and a predicate becomes
(defn- private-tag? [{:keys [group]}]
  (odd? group))
```

This is the most common Clojure style for this kind of record: plain maps with keyword keys.

### 2. `to-hex` parses *from* hex (`src/aoc/day01/solution.clj:10`)

It turns a hex string into a number, but its name suggests the reverse. A name like `parse-hex` or `hex->long` would say what it does. The `a->b` arrow naming is a common Clojure convention for conversions.

### 3. Copy-paste parameter name (`src/aoc/day01/solution.clj:51`)

`private-data-tag-key` receives a data tag, but its parameter is named `creator-tag`.

### 4. `data` and `lines` swap meanings (`src/aoc/day01/solution.clj:63-64`)

In `part2`, `data` holds the raw lines and `lines` holds the parsed tags. Names like `lines` and `tags` would match their contents.

### 5. Parsing is repeated in both parts (`src/aoc/day01/solution.clj:29-31, 63-64`)

Both parts call `parse` and then `map parse-dicom-line`. If `parse` did both, each part would start from parsed tags, and the parsing would live in a single place.

## What you did well

- **A set of `[group block]` vectors for the creator lookup** (line 56-60). It's the right data structure, the composite key compares by value, and each check is a constant-time lookup instead of a scan.
- **Symmetric key functions.** `creator-tag-key` and `private-data-tag-key` both return the same shape, and differ only in which byte they take. That keeps the matching logic obvious.
- **`remove` for "the ones without a creator"** (line 69). It reads as the intent, with no negation.
- **Hex literals and a chained comparison**: `(<= 0x10 element 0xFF)` on line 36 is idiomatic and reads like the puzzle.
- **Small, named, private functions**, with predicates ending in `?`. This is good Clojure hygiene.
- **Threaded pipelines** that read top to bottom.
- **The lazy `lines` sequence used twice** in `part2` is fine. Clojure caches the realized elements, so the parsing doesn't run twice.

## To learn next

- **Maps as records, with `{:keys [...]}` destructuring.** Most Clojure data is shaped this way, and it would simplify every function in this file.
- **`re-matches` with capture groups.** A single regex can validate and split a whole line, e.g. into group, element, VR and value, replacing the chain of `split` and `replace` calls.
- **`every-pred` and `some-fn`.** They build combined predicates from small ones, which pairs well with the many small predicates you already write.
