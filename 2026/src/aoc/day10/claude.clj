(ns aoc.day10.claude
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day10/input.txt")))

(def ^:private order ["ORM" "O01"])
(def ^:private result ["ORU" "R01"])

(defn- parse-segment [line]
  (let [[type & more] (str/split line #"\|")
        fields (cons type (if (= "MSH" type) (cons "|" more) more))]
    {:type   type
     :fields (mapv #(str/split % #"\^") fields)}))

(defn parse [input]
  (map parse-segment (str/split-lines input)))

(defn- msh? [segment]
  (= "MSH" (:type segment)))

(defn- patient-id [segment]
  (when (= "PID" (:type segment))
    (get-in segment [:fields 3 0])))

(defn- group-messages [segments]
  (reduce (fn [messages segment]
            (if (msh? segment)
              (conj messages [segment])
              (conj (pop messages) (conj (peek messages) segment))))
          []
          segments))

(defn- ->message [[msh & segments]]
  {:type    (vec (take 2 (get-in msh [:fields 9])))
   :patient (some patient-id segments)})

(defn- messages [input]
  (map ->message (group-messages (parse input))))

(defn- track [{:keys [ordered] :as acc} {:keys [type patient]}]
  (condp = type
    order  (update acc :ordered conj patient)
    result (cond-> acc
             (not (ordered patient)) (update :unsolicited inc))
    acc))

(defn part1 [input]
  (count (filter #(= order (:type %)) (messages input))))

(defn part2 [input]
  (:unsolicited (reduce track {:ordered #{} :unsolicited 0} (messages input))))

(comment
  (part1 input)
  (part2 input))
