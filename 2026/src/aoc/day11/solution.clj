(ns aoc.day11.solution
  (:require [clojure.java.io :as io]
            [clojure.math :as math]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day11/input.txt")))

(defn parse [input]
  (->> (str/split-lines input)
       (map (fn [line]
              (let [[id & attempts] (str/split line #" ")]
                {:id id :attempts (into [] attempts)})))))

(defn- successful? [{:keys [attempts]}]
  (and (< (count attempts) 5)
       (= (peek attempts) "ok")))

(defn part1 [input]
  (->> (parse input)
       (filter successful?)
       count))

(defn- wait-duration [n]
  (if (< 0 n 4)
    (int (math/pow 2 n))
    0))

(defn- step-duration [n attempt]
  (if (and (< n 4) (= attempt "timeout"))
    30
    0))

(defn- duration [{:keys [attempts]}]
  (reduce (fn [{:keys [n duration]} attempt]
            {:n (inc n)
             :duration (+ duration (wait-duration n) (step-duration n attempt))})
          {:n 0 :duration 0}
          attempts))

(defn part2 [input]
  (->> (parse input)
       (map (comp :duration duration))
       (reduce +)))

(comment
  (part1 input)
  (part2 input))
