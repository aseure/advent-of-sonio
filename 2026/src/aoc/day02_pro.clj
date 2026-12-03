(ns aoc.day02-pro
  (:require [clojure.string :as str]))

(def ^:private line-re
  #"(\S+) (\d+)\.(\d+)\.(\d+)(?:-(\S+))?")

(defn- parse-line [line]
  (let [[_ repo major minor patch prerelease] (re-matches line-re line)]
    {:repo repo
     :version (mapv parse-long [major minor patch])
     :prerelease prerelease}))

(defn parse [input]
  (map parse-line (str/split-lines input)))

(defn- latest [releases]
  (last (sort-by :version releases)))

(defn- version-sum [{:keys [version]}]
  (reduce + version))

(defn part1 [input]
  (count (filter :prerelease (parse input))))

(defn part2 [input]
  (->> (parse input)
       (remove :prerelease)
       (group-by :repo)
       vals
       (transduce (map (comp version-sum latest)) +)))
