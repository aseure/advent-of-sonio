(ns aoc.day04.claude
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day04/input.txt")))

(def ^:private line-re
  #"v1/(\d{4}/\d{2}/\d{2}/\d{2})/(rcpt-[0-9a-f]+)/[^/]+")

(defn- parse-line [line]
  (let [[_ hour receipt] (re-matches line-re line)]
    {:hour hour :receipt receipt}))

(defn parse [input]
  (map parse-line (str/split-lines input)))

(defn- first-seen-hour [uploads]
  (first (sort (map :hour uploads))))

(defn- receipt->first-hour [uploads]
  (update-vals (group-by :receipt uploads) first-seen-hour))

(def ^:private busiest-first
  (juxt (comp - val) key))

(defn part1 [input]
  (count (distinct (map :receipt (parse input)))))

(defn part2 [input]
  (->> (parse input)
       receipt->first-hour
       vals
       frequencies
       (sort-by busiest-first)
       ffirst))

(comment
  (part1 input)
  (part2 input))
