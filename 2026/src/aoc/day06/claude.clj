(ns aoc.day06.claude
  (:require [clojure.java.io :as io]
            [clojure.math :as math]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day06/input.txt")))

(def ^:private line-re
  #"(\S+) (\S+) -> (\d{3}) in (\d+)(ms|µs)")

(def ^:private ->micros
  {"ms" 1000
   "µs" 1})

(defn- parse-line [line]
  (let [[_ method path status amount unit] (re-matches line-re line)]
    {:method      method
     :path        path
     :status      (parse-long status)
     :duration-us (* (->micros unit) (parse-long amount))}))

(defn parse [input]
  (map parse-line (str/split-lines input)))

(defn- server-error? [{:keys [status]}]
  (<= 500 status 599))

(defn- percentile [p xs]
  (let [sorted (vec (sort xs))]
    (sorted (long (math/ceil (* p (dec (count sorted))))))))

(def ^:private slowest-first
  (juxt (comp - val) key))

(defn part1 [input]
  (count (filter server-error? (parse input))))

(defn- path->p95 [requests]
  (update-vals (group-by :path requests)
               #(percentile 0.95 (map :duration-us %))))

(defn part2 [input]
  (sort-by slowest-first (path->p95 (parse input))))

(comment
  (part1 input)
  (part2 input))
