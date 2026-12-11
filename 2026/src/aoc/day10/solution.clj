(ns aoc.day10.solution
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day10/input.txt")))

(defn- parse-field [field]
  (str/split field #"\^"))

(defn- parse-segment [line]
  (let [fields (str/split line #"\|")]
    {:fields (mapv parse-field fields)}))

(defn- msh? [segments]
  (= "MSH" (get-in segments [:fields 0 0])))

(defn- result? [segments]
  (and (msh? segments)
       (= "ORU" (get-in segments [:fields 8 0]))
       (= "R01" (get-in segments [:fields 8 1]))))

(defn- msh-order-segment? [segments]
  (and (msh? segments)
       (= "ORM" (get-in segments [:fields 8 0]))
       (= "O01" (get-in segments [:fields 8 1]))))

(defn- pid? [segments]
  (= "PID" (get-in segments [:fields 0 0])))

(defn- patient-id [segments]
  (when (pid? segments)
    (get-in segments [:fields 3 0])))

(defn parse [input]
  (map parse-segment (str/split-lines input)))

(defn part1 [input]
  (->> (parse input)
       (filter msh-order-segment?)
       count))

(defn- group-messages [acc segment]
  (if (msh? segment)
    (conj acc [segment])
    (conj (pop acc) (conj (peek acc) segment))))

(defn- interpret-messages [group]
  (when-let [patient-id (some patient-id group)]
    (let [kind (cond
                 (some msh-order-segment? group) :order
                 (some result? group) :result
                 :else :other)]
      {:patient-id patient-id :kind kind})))

(defn- find-unsolicited [{:keys [ordered] :as acc} {:keys [patient-id kind]}]
  (case kind
    :order (update acc :ordered conj patient-id)
    :result (if (contains? ordered patient-id)
              acc
              (update acc :unsolicited inc))
    :other acc))

(defn part2 [input]
  (let [segments (parse input)
        groups (reduce group-messages [] segments)
        messages (map interpret-messages groups)
        init {:ordered #{} :unsolicited 0}]
    (:unsolicited (reduce find-unsolicited init messages))))

(comment
  (part1 input)
  (part2 input))
