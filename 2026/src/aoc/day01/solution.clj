(ns aoc.day01.solution
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day01/input.txt")))

(defn parse [input]
  (str/split-lines input))

(defn- to-hex [s]
  (Long/parseLong s 16))

(defn- parse-tag [tag]
  (let [tag (str/replace tag #"\(|\)" "")
        [group element] (str/split tag #",")]
    [(to-hex group) (to-hex element)]))

(defn- parse-dicom-line [line]
  (let [splits (str/split line #" ")
        tag (nth splits 0)
        vr (nth splits 1)
        value (nth splits 2)]
    [(parse-tag tag) vr value]))

(defn- private-tag? [[[group _] _ _]]
  (odd? group))

(defn part1 [input]
  (let [data (parse input)]
    (->> data
         (map parse-dicom-line)
         (filter private-tag?)
         (count))))

(defn- reserved-block-tag? [[[_ element] _ _]]
  (<= 0x10 element 0xFF))

(defn- creator-tag? [parsed]
  (and (private-tag? parsed)
       (reserved-block-tag? parsed)))

(defn- creator-tag-key [creator-tag]
  (let [[[group element] _ _] creator-tag
        range (bit-and element 0xFF)]
    [group range]))

(defn- private-data-tag? [parsed]
  (and (private-tag? parsed)
       ((fn [[[_ element] _ _]] (>= element 1000)) parsed)))

(defn- private-data-tag-key [creator-tag]
  (let [[[group element] _ _] creator-tag
        range (bit-shift-right element 8)]
    [group range]))

(defn- make-creator-tag-set [lines]
  (->> lines
       (filter creator-tag?)
       (map creator-tag-key)
       set))

(defn part2 [input]
  (let [data (parse input)
        lines (map parse-dicom-line data)
        creator-tag-set (make-creator-tag-set lines)]
    (->> lines
         (filter private-data-tag?)
         (map private-data-tag-key)
         (remove #(contains? creator-tag-set %))
         (count))))

(comment
  (part1 input)
  (part2 input))
