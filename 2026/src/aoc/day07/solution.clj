(ns aoc.day07.solution
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day07/input.txt")))

(defn- parse-op [operation]
  (case operation
    "will be created" :create
    "will be updated in-place" :update
    "will be destroyed" :destroy
    "must be replaced" :replace))

(defn- parse-summary [line]
  (let [[_ address operation] (str/split line #" " 3)]
    {:address address :op (parse-op operation)}))

(defn parse [input]
  (map parse-summary (str/split-lines input)))

(defn part1 [input]
  (->> (parse input)
       (filter (comp #{:destroy :replace} :op))
       prn
       count))

(defn part2 [input]
  (let [data (parse input)]
    :todo))

(comment
  (part1 input)
  (part2 input))
