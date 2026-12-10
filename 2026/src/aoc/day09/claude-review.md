# Review of `src/aoc/day09/solution.clj`

## Summary

Both parts run on your input. Part 1 counts 326 minutes above 80. Part 2 returns `{:state :ok, :cooldown 5, :alert-count 10}`. I don't have the puzzle text, so I couldn't check the answers, but I did check part 2's behaviour against the rules on small hand-made sequences.

The structure is right: a `reduce` over the minutes, with an accumulator that holds the state, a counter and the number of alerts, and a `cond` that decides what each minute does. The `:else` branch now returns the accumulator, and the key names match.

Two rules aren't implemented yet, though. The monitor needs one minute too many for each transition, and a minute that breaks a streak doesn't reset the counter. On your input the two bugs happen to give the same count of 10 as the rules do, but on short sequences they give different answers, in both directions.

## Bugs

### 1. Each transition needs one minute too many (`src/aoc/day09/solution.clj:17-21`, `:23-27`, `:33`)

The counter starts at 5 and the first branch decrements it while it's positive. After 5 minutes above 80 it's at 0, but the transition only happens in the `zero?` branch, which needs *another* minute above 80. So the monitor goes to ALERT on the 6th consecutive minute, not the 5th. Recovery has the same off-by-one: 3, then 2, 1, 0, then a 4th minute below 70.

| minutes | rules | your code |
|---|---|---|
| 5 × 85 | 1 alert | 0 alerts |
| 5 × 85, then 3 × 60, then 5 × 85 | 2 alerts | 1 alert |

Hint: count on paper. Write the counter's value after each of the five minutes, and mark the minute where the branch that switches state runs. Then decide whether to fix the starting value or the test that triggers the transition, and check both transitions.

### 2. A broken streak doesn't reset the counter (`src/aoc/day09/solution.clj:29`)

The rules say *consecutive* minutes. In OK, a minute at 80 or below interrupts the streak, so the next minute above 80 has to start counting from scratch. Your `:else` returns `acc` unchanged, so the counter keeps the progress from before the interruption.

| minutes | rules | your code |
|---|---|---|
| 4 × 85, 75, 2 × 85 | 0 alerts | 1 alert |

The same goes for recovery. In ALERT, a minute at 70 or above should restart the count of minutes below 70.

Hint: list the cases where a minute *doesn't* count toward leaving the current state. For each of them, what should happen to the counter? Right now they all fall into `:else`.

On your input, bug 1 delays each transition and bug 2 speeds some up. They end up with the same 10 alerts as the rules, which is luck. Don't take the matching count as proof.

### 3. `part2` returns the accumulator (`src/aoc/day09/solution.clj:34`)

The question is "how many times did the monitor go to ALERT", so the answer is one number. Return `:alert-count` rather than the whole map.

## Idioms and gotchas

### 1. The same rule is written twice (`src/aoc/day09/solution.clj:17-27`)

The OK branches and the ALERT branches have the same shape: "does this minute count, has the counter reached the threshold, if so switch". Only the test (`> 80` or `< 70`), the threshold (5 or 3) and the target state differ. With four `and` clauses, each fix has to be made twice, and nothing makes sure both copies stay the same. Bug 1 is in both copies already.

A common Clojure answer is to put what differs in a map keyed by state, and to write the logic once:

```clojure
(def ^:private transitions
  {:ok    {:counts? #(> % 80) :needed 5 :to :alert}
   :alert {:counts? #(< % 70) :needed 3 :to :ok}})
```

The reducer then looks up `(transitions state)` and works with `counts?`, `needed` and `to`, without mentioning `:ok` or `:alert` again. Adding a third state becomes one more entry in the map.

### 2. Rebuilding the accumulator instead of updating it (`src/aoc/day09/solution.clj:21`, `:27`)

The transition branches build a new map from scratch, so they have to restate every field, including `:alert-count alert-count`, which doesn't change. If you add a field later, these branches will silently drop it. Starting from `acc` and changing only what changes avoids that:

```clojure
;; before
{:state :ok :cooldown 5 :alert-count alert-count}

;; after
(assoc acc :state :ok :cooldown 5)
```

`assoc` takes several key/value pairs at once, and `cond->` adds a step only when it applies, for example incrementing the alert count only when the new state is `:alert`.

## Naming and structure

### 1. `:cooldown` (`src/aoc/day09/solution.clj:15`)

A cooldown is usually a waiting period that runs no matter what happens. Here the value counts consecutive qualifying minutes, toward a threshold. `:streak` (counting up) or `:remaining` (counting down) says what it is. Counting up is also easier to reset: the reset value is always 0, while counting down, it depends on the state.

### 2. `alert-reducer` (`src/aoc/day09/solution.clj:15`)

As on day 8, the name says how the function is used rather than what it does. It advances the monitor by one minute, so `step` or `tick` reads better in `(reduce step initial-monitor minutes)`.

## What is done well

- **A `reduce` with a state machine in the accumulator** (`:15-34`). It's exactly the right tool, and a big step from the sliding-window idea.
- **Destructuring the accumulator in the parameters with `:as`** (`:15`). You have both the fields and the whole map, and `(update acc …)` keeps the fields you don't touch.
- **Branches on `(= state …)` first** (`:17`, `:20`, `:23`, `:26`). The rules really are different per state, and the code makes that visible.
- **Strict comparisons** (`:12`, `:17`, `:23`). `(< 80 cpu)` and `(< cpu 70)` match "strictly above" and "strictly below". Your input has 16 minutes at exactly 80 and 12 at exactly 70, so this matters.

## What to learn next

1. **Testing on small, hand-made inputs.** Both bugs show up on sequences of five to seven numbers whose answer you can work out in your head. Use `reductions` instead of `reduce` to see the accumulator after every minute, and keep those sequences as tests.
2. **Data-driven logic.** When branches differ only by constants, put the constants in a map and write the logic once. Day 5's `units` table was the same idea.
3. **Updating rather than rebuilding maps.** `assoc` with several pairs, `update`, and `cond->` keep the fields you don't mention, so adding a field never breaks existing branches.
