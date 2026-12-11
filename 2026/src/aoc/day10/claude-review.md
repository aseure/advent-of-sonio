# Review of `src/aoc/day10/solution.clj`

## Summary

Both parts run, and both give the answer the puzzle statement gives on its example: 1 for each part. On your input, part 1 counts 98 orders and part 2 counts 50 unsolicited results. I couldn't check those against the accepted answers.

This is a solid solution to a fiddly format. The MSH numbering trap is handled (MSH-9 at index 8), the message type is compared on its first two components so that `ORM^O01^ORM_O01` counts, and part 2 has the right shape: group the segments into messages, reduce each message to a patient and a kind, then walk the messages in order with a set of patients who have had an order.

No bugs on this input. What's left is a latent crash, some duplication around the message type, and names that still say "segments" where they mean one segment.

## Bugs

None found on this input. Two inputs would break part 2:

- **A message without a PID** (`src/aoc/day10/solution.clj:48`, `:66`). `interpret-messages` returns `nil` for it, `map` keeps that `nil`, and in `find-unsolicited` the destructured `kind` is `nil`. `case` has no clause for `nil` and no default, so it throws "No matching clause". All 300 messages in your input have exactly one PID, so it doesn't happen today. Hint: decide whether such a message should be skipped or still counted, then make the pipeline say so explicitly instead of depending on a `nil` reaching `case`.
- **A segment before the first MSH** (`src/aoc/day10/solution.clj:45`). `(pop [])` throws "Can't pop empty vector". Your input starts with MSH, so this is a property of the format, not a bug. Worth knowing where it would fail.

## Idioms and gotchas

### 1. The message type is checked in two near-identical predicates (`src/aoc/day10/solution.clj:17-25`)

`result?` and `msh-order-segment?` differ only in two strings. Each repeats the MSH check and the index 8, so a fix to one, such as the field position, has to be made in both. In Clojure, a value that has several parts is usually compared as data. Pull out the first two components once, then compare them with a vector:

```clojure
;; before
(and (msh? segments)
     (= "ORM" (get-in segments [:fields 8 0]))
     (= "O01" (get-in segments [:fields 8 1])))

;; after
(defn- message-type [msh]
  (vec (take 2 (get-in msh [:fields 8]))))

(= ["ORM" "O01"] (message-type msh))
```

`=` compares vectors element by element, so `["ORM" "O01"]` is a complete description of "an order". The two kinds of message become two constants, and `case` or `condp =` can dispatch on them.

### 2. The MSH exception leaks into the rest of the code (`src/aoc/day10/solution.clj:19`, `:24`)

Index 8 for MSH-9 is correct, but only because MSH is numbered differently from every other segment. Every place that reads an MSH field has to remember to subtract one. A common approach is to normalise once, at the parsing boundary: when the segment is MSH, insert the field separator back as field 1, and from then on index N is field N for every segment. The rest of the code then uses the numbers from the HL7 documentation directly. Part 2 of a puzzle like this, or a real integration, tends to read more fields, and that's where the off-by-one would come back.

### 3. Searching every segment for the MSH (`src/aoc/day10/solution.clj:50-51`)

`(some msh-order-segment? group)` checks every segment of the message, but the MSH is always the first one, by construction of `group-messages`. Destructuring the group as `[msh & segments]` says that directly, and `some patient-id` can then run over the remaining segments only.

## Naming and structure

### 1. `segments` for one segment (`src/aoc/day10/solution.clj:14`, `:17`, `:22`, `:27`, `:30`)

Every predicate takes a single segment, but the parameter is called `segments`. A plural name makes the reader expect a collection, and in `group-messages` and `interpret-messages` there *are* collections of segments nearby. `segment` removes the doubt.

### 2. The local `patient-id` shadows the function `patient-id` (`src/aoc/day10/solution.clj:48`)

`(some patient-id group)` runs before the binding, so it works. But inside the `let` body, `patient-id` is a string, and anyone who later calls the function there gets "String cannot be cast to IFn". Same trap as `mod` (day 7) and `version-bump` (day 8). `patient` is enough.

### 3. Names that describe the mechanism (`src/aoc/day10/solution.clj:42`, `:47`, `:55`)

- `group-messages` is the step of the reduce, not the grouping itself: it adds one segment to the messages built so far. Either rename it to what it does, or move the `reduce` inside it so that `(group-messages segments)` does what the name says.
- `interpret-messages` takes one message. `->message` or `summarize` is singular and says what comes out.
- `find-unsolicited` doesn't find anything: it advances the tracking state by one message. `track` or `step`, as on day 9.

`msh-order-segment?` next to `result?` is also inconsistent: one name says "MSH" and "segment", the other doesn't, for two functions that do the same kind of check.

## What is done well

- **`(some patient-id group)`** (`:48`). Because `patient-id` returns `nil` for anything that isn't a PID, `some` finds the patient in one call. That's exactly the right pairing.
- **A set in the accumulator, with `contains?`** (`:57-58`, `:67`). Constant-time "has this patient had an order so far", and the initial value `#{}` is explicit, so `conj` keeps it a set.
- **"Earlier in the file" respected** (`:68`). Walking the messages in order with a `reduce`, instead of collecting all ordered patients first, is the subtle point of part 2, and you got it.
- **`peek` and `pop` on a vector** (`:45`). The idiomatic constant-time way to change the last group.
- **Comparing the first two components** (`:19-20`, `:24-25`). Both `ORM^O01` and `ORM^O01^ORM_O01` count as orders, as the statement requires.
- **`mapv` at every level** (`:12`). `get-in` works on the result, which is what failed earlier with a lazy `map`.

## What to learn next

1. **Normalising irregular formats at the boundary.** Fix exceptions like MSH numbering once, in `parse`, so the rest of the code sees one regular shape.
2. **Domain values as data.** A message type as the vector `["ORM" "O01"]`, compared with `=` and dispatched on with `case` or `condp =`, instead of a predicate per type.
3. **Destructuring sequences.** `[msh & segments]` names the parts of a group by position, which removes searches like `(some msh-order-segment? group)` when the position is known.
