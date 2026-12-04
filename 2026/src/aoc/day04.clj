(ns aoc.day04
  (:require [clojure.string :as str]))

(defn parse [input]
  (str/split-lines input))

(defn part1 [input]
  (let [data (parse input)]
    (->> data
         (map #(str/split % #"/" 7))
         (map #(nth % 5))
         distinct
         count)))

(defn part2 [input]
  (let [data (parse input)]
    :todo))
