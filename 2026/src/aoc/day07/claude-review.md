# Review of `src/aoc/day07/solution.clj`

## Summary

Both parts run on your input. Part 1 counts 182 resources that will be destroyed or replaced. Part 2 returns `["datadog_monitors" 69]`, the module with the most changes. I couldn't check them against the puzzle's example or the accepted answers, because I don't have the puzzle text.

This is clean code. `parse` turns each line into a map once, the operations become keywords through a `case` that fails loudly on anything unexpected, and both parts are short pipelines. Counting a replacement as two changes, a destroy plus a create, is a domain detail many people would miss.

No bugs on this input. The remaining points are a regex that works by luck of the input's shape, a name that shadows `clojure.core`, and a few names.

## Bugs

None found on this input. Idiom 1 describes an input shape that would break `parse-module`.

`part2` returns a `[module count]` pair. Check whether the puzzle wants the pair, the module name or the count, and return only that. The day 5 and day 6 reviews made the same point.

## Idioms and gotchas

### 1. `module-re` isn't anchored and stops only at a dot (`src/aoc/day07/solution.clj:14`)

`#"module\.(.+?)\."` works for every line in your input, but for two reasons that aren't written in the pattern:

- **It isn't anchored.** `re-find` finds `module.` anywhere in the address, followed by a dot. Today it always lands on the first segment, because `module.` only appears at the start or in nested modules. But a root resource with an index containing that text, like `aws_ssm_parameter.config["module.dns.x"]`, would be counted in a module called `dns` instead of `root`. With `^`, the pattern says what you mean: the module is at the start of the address.
- **It stops only at a dot.** A top-level module with an index, like `module.dns["a"].aws_route53_record.x`, would give a module called `dns["a"]`, so each index would count as a separate module. Your input has indexes only on nested modules, which this pattern never reaches.

`[^.]+` ("characters other than a dot") is also more usual than `.+?\.` for "up to the next dot". It can't run past the dot, so it needs no laziness and no trailing `\.`:

```clojure
;; before
#"module\.(.+?)\."

;; after
#"^module\.([^.\[]+)"
```

### 2. `mod` shadows `clojure.core/mod` (`src/aoc/day07/solution.clj:17`)

`mod` is the modulo function. Inside `parse-module`, the local binding hides it. Nothing breaks here, because the function is two lines long. But shadowing a core name is a classic Clojure trap: someone who later adds `(mod n 2)` inside that scope gets "String cannot be cast to IFn". clj-kondo warns about it. `module` is the obvious name, and it's what the data is.

The same goes for rebinding `operation` (line 23): the name holds a string on line 22 and a keyword on line 23. Pick a second name, such as `op`, which is also the key you store it under.

### 3. Summing per group (`src/aoc/day07/solution.clj:38-39`)

The anonymous function is fine and much easier to read than the `comp`/`partial` version. Two other forms are worth knowing. `transduce` is the idiomatic form for "transform, then reduce":

```clojure
(update-vals grouped-by-module #(transduce (map :change-count) + %))
```

And since the groups exist only to be summed, you can skip `group-by` and accumulate the totals in one pass:

```clojure
(reduce (fn [totals {:keys [module change-count]}]
          (update totals module (fnil + 0) change-count))
        {}
        (parse input))
```

## Naming and structure

### 1. `parse-summary` parses a change, not a summary (`src/aoc/day07/solution.clj:21`)

Each line describes one planned change to one resource. A summary would be the plan's totals line. `parse-change` or `parse-line` says what it does.

### 2. The full line is split by position (`src/aoc/day07/solution.clj:22`)

`(str/split line #" " 3)` relies on the address never containing a space and on the first token always being `#`. Both hold here. But this is the fourth day in a row where the parsing would be clearer and stricter as one `re-matches` over the whole line, with a group per field. A line with an unexpected shape then gives `nil` instead of a half-parsed map.

## What is done well

- **`case` with no default** (`:8-12`). An unknown phrase throws `IllegalArgumentException` straight away, instead of passing `nil` downstream. Leaving the default out on purpose is the right call for input you expect to be closed.
- **`:change-count` as data** (`:27`). Encoding "a replacement is a destroy plus a create" once, in the parsed map, keeps the rule out of the parts.
- **A set as a predicate** (`:34`). `(comp #{:destroy :replace} :op)` is the idiomatic membership filter.
- **A compound sort key with an explicit tie-break** (`:40`). Most changes first, then alphabetical. The top two counts here are unique, but the code doesn't rely on that.
- **A `"root"` fallback with `if-let`** (`:17-19`). Resources outside any module get a real group name instead of `nil`, which would have been a confusing key in the grouped map.

## What to learn next

1. **Regex anchors and negated classes.** `^`, `$` and `[^…]+` express "at the start" and "up to the next separator" directly, instead of relying on lazy quantifiers and the input's luck.
2. **`transduce`.** It's the general tool for "transform each item, then fold". You'll see it in idiomatic Clojure wherever `(reduce f (map g xs))` would appear.
3. **Linting with clj-kondo.** It catches shadowed core names like `mod` and many other traps as you type. Conjure, which you already use, works well alongside it.
