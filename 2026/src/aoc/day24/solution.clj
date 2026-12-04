(ns aoc.day24.solution
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day24/input.txt")))

(defn parse [input]
  (str/split-lines input))

(defn part1 [input]
  (let [data (parse input)]
    :todo))

(defn part2 [input]
  (let [data (parse input)]
    :todo))

(comment
  (part1 input)
  (part2 input))
