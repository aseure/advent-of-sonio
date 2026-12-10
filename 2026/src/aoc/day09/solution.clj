(ns aoc.day09.solution
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day09/input.txt")))

(defn parse [input]
  (map parse-long (str/split-lines input)))

(defn part1 [input]
  (->> (parse input)
       (filter #(< 80 %))
       count))

(defn- alert-reducer [{:keys [state cooldown alert-count] :as acc} cpu]
  (cond
    (and (= :ok state) (< 80 cpu) (pos? cooldown))
    (update acc :cooldown dec)

    (and (= :ok state) (< 80 cpu) (zero? cooldown))
    {:state :alert :cooldown 3 :alert-count (inc alert-count)}

    (and (= :alert state) (< cpu 70) (pos? cooldown))
    (update acc :cooldown dec)

    (and (= :alert state) (< cpu 70) (zero? cooldown))
    {:state :ok :cooldown 5 :alert-count alert-count}

    :else acc))

(defn part2 [input]
  (let [values (parse input)
        init-state {:state :ok :cooldown 5 :alert-count 0}]
    (reduce alert-reducer init-state values)))

(comment
  (part1 input)
  (part2 input))
