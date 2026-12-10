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

(def ^:private module-re #"module\.(.+?)\.")

(defn- parse-module [address]
  (if-let [[_ mod] (re-find module-re address)]
    mod
    "root"))

(defn- parse-summary [line]
  (let [[_ address operation] (str/split line #" " 3)
        operation (parse-op operation)]
    {:address address
     :module (parse-module address)
     :op operation
     :change-count (if (= operation :replace) 2 1)}))

(defn parse [input]
  (map parse-summary (str/split-lines input)))

(defn part1 [input]
  (->> (parse input)
       (filter (comp #{:destroy :replace} :op))
       count))

(defn part2 [input]
  (let [grouped-by-module (group-by :module (parse input))
        module->change-count (update-vals grouped-by-module #(reduce + (map :change-count %)))]
    (first (sort-by (juxt (comp - val) key) module->change-count))))

(comment
  (part1 input)
  (part2 input))
