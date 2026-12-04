(ns aoc.day02.solution
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day02/input.txt")))

;; "sonio-core 1.12.0-rc.1" -> repo, major, minor, patch, prerelease (value may be empty)
(def ^:private line-re
  #"(\S+) (\d+)\.(\d+)\.(\d+)(?:-(\S+))?")

(defn- parse-line [line]
  (let [[_ repo major minor patch prerelease] (re-matches line-re line)
        [major minor patch] (map parse-long [major minor patch])]
    {:repo repo :major major :minor minor :patch patch :prerelease prerelease}))

(defn parse [input]
  (keep parse-line (str/split-lines input)))

(def ^:private prerelease?
  :prerelease)

(defn part1 [input]
  (let [data (parse input)]
    (->> data
         (filter prerelease?)
         count)))

(def ^:private stable?
  (complement prerelease?))

(def ^:private version-key (juxt :major :minor :patch))

(defn- pick-latest [v1 v2]
  (last (sort-by version-key [v1 v2])))

(defn- assoc-latest [acc parsed]
  (let [{:keys [repo]} parsed]
    (update acc repo pick-latest parsed)))

(defn- sum-version [{:keys [major minor patch]}]
  (+ major minor patch))

(defn part2 [input]
  (let [data (parse input)]
    (->> data
         (filter stable?)
         (reduce assoc-latest {})
         vals
         (map sum-version)
         (reduce +))))

(comment
  (part1 input)
  (part2 input))
