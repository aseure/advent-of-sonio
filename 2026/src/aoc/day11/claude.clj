(ns aoc.day11.claude
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day11/input.txt")))

(def ^:private max-attempts 4)
(def ^:private timeout-seconds 30)

(defn parse [input]
  (for [line (str/split-lines input)]
    (let [[id & outcomes] (str/split line #":?\s+")]
      {:id id :outcomes outcomes})))

(defn- attempts [{:keys [outcomes]}]
  (let [[failures from-ok] (split-with #(not= "ok" %) (take max-attempts outcomes))]
    (concat failures (take 1 from-ok))))

(defn- succeeded? [message]
  (= "ok" (last (attempts message))))

(defn- backoff-seconds [retry]
  (bit-shift-left 1 retry))

(defn- seconds-spent [message]
  (let [attempts (attempts message)]
    (+ (reduce + (map backoff-seconds (range 1 (count attempts))))
       (* timeout-seconds (count (filter #{"timeout"} attempts))))))

(defn part1 [input]
  (count (filter succeeded? (parse input))))

(defn part2 [input]
  (transduce (map seconds-spent) + (parse input)))

(comment
  (part1 input)
  (part2 input))
