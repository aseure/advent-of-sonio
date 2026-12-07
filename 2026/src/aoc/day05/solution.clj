(ns aoc.day05.solution
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day05/input.txt")))

(defn- parse-cpu [line]
  (when-let [cpu (condp re-find line
                   #"cpu=(\d+(?:\.\d+)?)\s" :>> (fn [[_ cpu]] (* 1000 (parse-double cpu)))
                   #"cpu=(\d+(?:\.\d+)?)m\s" :>> (fn [[_ cpu]] (parse-double cpu))
                   nil)]
    {:cpu cpu}))

(defn part1 [input]
  (->> (str/split-lines input)
       (map parse-cpu)
       (map :cpu)
       (reduce +)))

(defn part2 [input]
  :todo)

(comment
  (part1 input)
  (part2 input))
