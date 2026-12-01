(ns aoc.day01
  (:require [clojure.string :as str]))

(defn parse [input]
  (str/split-lines input))

(defn- parse-tag [tag]
  (let [tag (str/replace tag #"\(|\)" "")
        [group element] (str/split tag #",")]
    [group element]))

(defn- parse-dicom-line [line]
  (let [splits (str/split line #" ")
        tag (nth splits 0)
        vr (nth splits 1)
        value (nth splits 2)]
    [(parse-tag tag) vr value]))

(defn part1 [input]
  (let [data (parse input)]
    (->> data
         (map parse-dicom-line)
         (map (fn [[[group _] _ _]] group))
         (map #(Long/parseLong % 16))
         (filter odd?)
         (count))))

(defn part2 [input]
  (let [data (parse input)]
    :todo))
