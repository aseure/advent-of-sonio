(ns aoc.day08.solution
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day08/input.txt")))

(def ^:private commit-re
  #"(\w+)(?:\(([^)]+)\))?(!)?: (.+)")

(defn- parse-line [line]
  (if (= "=== release" line)
    {:kind :release}
    (when-let [[_ type scope bang description] (re-matches commit-re line)]
      {:kind :commit
       :type type
       :scope scope
       :breaking (some? bang)
       :description description})))

(defn parse [input]
  (map parse-line (str/split-lines input)))

(defn- feat? [{:keys [kind type]}]
  (and (= :commit kind) (= "feat" type)))

(defn part1 [input]
  (->> (parse input)
       (filter feat?)
       count))

(defn- release? [{:keys [kind]}]
  (= :release kind))

(defn- breaking? [{:keys [kind breaking]}]
  (and (= :commit kind) (= true breaking)))

(defn- version-bump [commits]
  (cond
    (some breaking? commits) :major
    (some feat? commits) :minor
    :else :patch))

(defn- version-reducer [acc version-bump]
  (let [{:keys [major minor patch]} acc]
    (case version-bump
      :major {:major (inc major) :minor 0 :patch 0}
      :minor {:major  major :minor (inc minor) :patch 0}
      :patch {:major  major :minor minor :patch (inc patch)})))

(defn part2 [input]
  (let [release-commits (->> (parse input)
                             (partition-by release?)
                             (filter (complement release?)))
        version-bumps (map version-bump release-commits)
        start-version {:major 1 :minor 0 :patch 0}]
    (reduce version-reducer start-version version-bumps)))

(comment
  (part1 input)
  (part2 input))
