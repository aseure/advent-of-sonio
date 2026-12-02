(ns aoc.day02
  (:require [clojure.string :as str]))

;; "sonio-core 1.12.0-rc.1" -> repo, major, minor, patch, rc (value may be empty)
(def ^:private line-re
  #"(\S+) (\d+)\.(\d+)\.(\d+)(?:-rc(\d+))?")

(defn- parse-line [line]
  (when-let [[_ & groups] (re-matches line-re line)]
    (let [[repo major minor patch rc] (map #(some-> % parse-long) groups)]
      {:repo repo :major major :minor minor :patch patch :rc rc})))

(defn parse [input]
  (keep parse-line (str/split-lines input)))

(defn part1 [input]
  (let [data (parse input)]
    :todo))

(defn part2 [input]
  (let [data (parse input)]
    :todo))
