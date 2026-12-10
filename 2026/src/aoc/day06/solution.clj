(ns aoc.day06.solution
  (:require [clojure.java.io :as io]
            [clojure.math :as math]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day06/input.txt")))

(def ^:private re-log #" (.*) -> (\d+) in (.*)$")

(defn- parse-duration [s]
  (condp re-find s
    #"(\d+)ms" :>> (fn [[_ ms]] (* 1000 (parse-long ms)))
    #"(\d+)µs" :>> (fn [[_ us]]  (parse-long us))
    nil))

(defn parse-log [line]
  (let [[_ path status duration] (re-find re-log line)]
    {:path path
     :status (parse-long status)
     :duration (parse-duration duration)}))

(defn parse [input]
  (->> input
       str/split-lines
       (map parse-log)))

(defn part1 [input]
  (->> (parse input)
       (filter #(<= 500 (:status %) 599))
       count))

(defn- compute-p95 [durations]
  (let [sorted (vec (sort durations))
        size (count sorted)
        pos (int (math/ceil (* 0.95 (dec size))))]
    (nth sorted pos)))

(defn part2 [input]
  (let [path->durations (update-vals (group-by :path (parse input)) (partial map :duration))
        path->p95 (update-vals path->durations compute-p95)]
    (sort-by (juxt (comp - val) key) path->p95)))

(comment
  (part1 input)
  (part2 input))
