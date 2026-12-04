(ns aoc.day04.solution
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day04/input.txt")))

(defn parse [input]
  (str/split-lines input))

(def ^:private line-re
  #"v1/(\d{4}/\d{2}/\d{2}/\d{2})/(rcpt-[a-f0-9]+)/.*")

(defn parse-key [line]
  (let [[_ time-prefix receipt] (re-matches line-re line)]
    {:time-prefix time-prefix :receipt receipt}))

(defn part1 [input]
  (let [data (parse input)]
    (->> data
         (map #(str/split % #"/" 7))
         (map #(nth % 5))
         distinct
         count)))

(defn part2 [input]
  (-> (->> (parse input)
           (take 20)
           (map parse-key)
           (group-by :receipt))
      (update-vals (comp sort (partial mapv :time-prefix)))
      ; (->> (group-by val))
      ;; reduce by max
      prn))

(comment
  (part1 input)
  (part2 input))
