(ns aoc.day03.solution
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day03/input.txt")))

(import '(java.time LocalTime)
        '(java.time.format DateTimeFormatter))

(defn- parse-hms [ts]
  (let [formatter (DateTimeFormatter/ofPattern "HH:mm:ss")]
    (LocalTime/parse ts formatter)))

(defn parse-line [line]
  (let [[ts door] (str/split line #"\s" 2)]
    {:ts (parse-hms ts) :door door}))

(defn- in-window [t1 t2]
  (< (- (.toSecondOfDay t2) (.toSecondOfDay t1)) 5))

(defn- dedup-by [times]
  (reduce (fn [acc ts]
            (if-let [last-ts (peek acc)]
              (if (in-window last-ts ts) acc (conj acc ts))
              (conj acc ts)))
          []
          times))

(defn parse [input]
  (->> (str/split-lines input)
       (map parse-line)))

(defn part1 [input]
  (->> (parse input)
       (group-by :door)
       vals
       (map (comp count dedup-by sort (partial map :ts)))
       (reduce +)))

(defn- dedup-by-buggy [times]
  (first
   (reduce (fn [[accepted prev] ts]
             [(if (and prev (in-window prev ts))
                accepted
                (conj accepted ts))
              ts])
           [[] nil]
           times)))

(defn part2 [input]
  (->> (parse input)
       (group-by :door)
       vals
       (map (comp count dedup-by-buggy sort (partial map :ts)))
       (reduce +)))

(comment
  (part1 input)
  (part2 input))
