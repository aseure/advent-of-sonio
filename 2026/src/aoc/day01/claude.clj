(ns aoc.day01.claude
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day01/input.txt")))

(def ^:private line-re
  #"\(([0-9A-F]{4}),([0-9A-F]{4})\) (\S+) (.*)")

(defn- parse-hex [s]
  (Long/parseLong s 16))

(defn- parse-line [line]
  (let [[_ group element vr value] (re-matches line-re line)]
    {:group (parse-hex group)
     :element (parse-hex element)
     :vr vr
     :value value}))

(defn parse [input]
  (map parse-line (str/split-lines input)))

(def ^:private private-tag? (comp odd? :group))

(defn- creator-tag? [{:keys [element]}]
  (<= 0x10 element 0xFF))

(defn- data-tag? [{:keys [element]}]
  (>= element 0x1000))

(defn- reserved-block [{:keys [group element]}]
  [group element])

(defn- owning-block [{:keys [group element]}]
  [group (bit-shift-right element 8)])

(defn part1 [input]
  (count (filter private-tag? (parse input))))

(defn part2 [input]
  (let [tags (filter private-tag? (parse input))
        reserved (into #{} (comp (filter creator-tag?) (map reserved-block)) tags)]
    (->> tags
         (filter data-tag?)
         (map owning-block)
         (remove reserved)
         count)))

(comment
  (part1 input)
  (part2 input))
