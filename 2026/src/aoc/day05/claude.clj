(ns aoc.day05.claude
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day05/input.txt")))

(def ^:private line-re
  #"(\S+) (\S+) cpu=(\d+(?:\.\d+)?)(m?) mem=(\d+(?:\.\d+)?)([A-Za-z]*)")

(def ^:private ->millicores
  {""  1000
   "m" 1})

(def ^:private ->bytes
  {"K"  1e3
   "M"  1e6
   "G"  1e9
   "Ki" 1024
   "Mi" (* 1024 1024)
   "Gi" (* 1024 1024 1024)})

(defn- quantity [scale amount unit]
  (some-> (scale unit) (* (parse-double amount))))

(defn- parse-line [line]
  (let [[_ pod node cpu cpu-unit mem mem-unit] (re-matches line-re line)]
    {:pod  pod
     :node node
     :cpu  (quantity ->millicores cpu cpu-unit)
     :mem  (quantity ->bytes mem mem-unit)}))

(defn parse [input]
  (map parse-line (str/split-lines input)))

(defn part1 [input]
  (->> (parse input)
       (map :cpu)
       (reduce +)
       double
       Math/round))

(defn part2 [input]
  (:node (apply max-key :mem (parse input))))

(comment
  (part1 input)
  (part2 input))
