(ns aoc.day03-pro
  (:require [clojure.string :as str])
  (:import (java.time LocalTime)))

(def ^:private cooldown-seconds 5)

(defn- parse-line [line]
  (let [[time door] (str/split line #" " 2)]
    {:door door
     :second (.toSecondOfDay (LocalTime/parse time))}))

(defn parse [input]
  (->> (str/split-lines input)
       (map parse-line)
       (group-by :door)
       vals
       (map #(mapv :second %))))

(defn- cooled-down? [earlier later]
  (>= (- later earlier) cooldown-seconds))

(defn- accepted [seconds]
  (reduce (fn [accepted t]
            (if (or (empty? accepted) (cooled-down? (peek accepted) t))
              (conj accepted t)
              accepted))
          []
          seconds))

(defn- accepted-buggy [seconds]
  (->> (partition 2 1 seconds)
       (keep (fn [[prev t]] (when (cooled-down? prev t) t)))
       (cons (first seconds))))

(defn- count-accepted [rule input]
  (transduce (map (comp count rule)) + (parse input)))

(defn part1 [input]
  (count-accepted accepted input))

(defn part2 [input]
  (count-accepted accepted-buggy input))
