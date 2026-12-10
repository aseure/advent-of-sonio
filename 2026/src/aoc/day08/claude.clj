(ns aoc.day08.claude
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day08/input.txt")))

(def ^:private commit-re
  #"(\w+)(?:\(([^)]+)\))?(!)?: (.+)")

(defn- parse-line [line]
  (if (= "=== release" line)
    {:kind :release}
    (when-let [[_ type scope bang description] (re-matches commit-re line)]
      (cond-> {:kind :commit :type type :description description}
        scope (assoc :scope scope)
        bang  (assoc :breaking? true)))))

(defn parse [input]
  (keep parse-line (str/split-lines input)))

(defn- release? [entry]
  (= :release (:kind entry)))

(defn- feat? [entry]
  (= "feat" (:type entry)))

(defn- releases [entries]
  (first
   (reduce (fn [[released pending] entry]
             (if (release? entry)
               [(conj released pending) []]
               [released (conj pending entry)]))
           [[] []]
           entries)))

(defn- bump-kind [commits]
  (cond
    (some :breaking? commits) :major
    (some feat? commits)      :minor
    :else                     :patch))

(defn- bump [[major minor patch] kind]
  (case kind
    :major [(inc major) 0 0]
    :minor [major (inc minor) 0]
    :patch [major minor (inc patch)]))

(defn part1 [input]
  (count (filter feat? (parse input))))

(defn part2 [input]
  (->> (parse input)
       releases
       (map bump-kind)
       (reduce bump [1 0 0])
       (str/join ".")))

(comment
  (part1 input)
  (part2 input))
