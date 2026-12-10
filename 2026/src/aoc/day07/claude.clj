(ns aoc.day07.claude
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day07/input.txt")))

(def ^:private line-re
  #"# (\S+) (.+)")

(def ^:private module-re
  #"^module\.([^.\[]+)")

(defn- parse-op [phrase]
  (case phrase
    "will be created"          :create
    "will be updated in-place" :update
    "will be destroyed"        :destroy
    "must be replaced"         :replace))

(defn- module-of [address]
  (or (second (re-find module-re address))
      "root"))

(defn- parse-line [line]
  (let [[_ address phrase] (re-matches line-re line)]
    {:address address
     :module  (module-of address)
     :op      (parse-op phrase)}))

(defn parse [input]
  (map parse-line (str/split-lines input)))

(defn- change-count [{:keys [op]}]
  (if (= :replace op) 2 1))

(defn- module->change-count [changes]
  (reduce (fn [totals change]
            (update totals (:module change) (fnil + 0) (change-count change)))
          {}
          changes))

(def ^:private most-changes-first
  (juxt (comp - val) key))

(defn part1 [input]
  (count (filter (comp #{:destroy :replace} :op) (parse input))))

(defn part2 [input]
  (first (sort-by most-changes-first (module->change-count (parse input)))))

(comment
  (part1 input)
  (part2 input))
