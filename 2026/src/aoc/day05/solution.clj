(ns aoc.day05.solution
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day05/input.txt")))

(defn- parse-cpu [line]
  (when-let [cpu (condp re-find line
                   #"cpu=(\d+(?:\.\d+)?)\s" :>> (fn [[_ cpu]] (* 1000 (parse-double cpu)))
                   #"cpu=(\d+(?:\.\d+)?)m\s" :>> (fn [[_ cpu]] (parse-double cpu))
                   nil)]
    {:cpu cpu}))

(defn part1 [input]
  (->> (str/split-lines input)
       (map parse-cpu)
       (map :cpu)
       (reduce +)))

(def ^:private units
  {:cpu {""   1000
         "m"  1}
   :mem {"K"  1e3
         "M"  1e6
         "G"  1e9
         "Ki" 1024
         "Mi" (* 1024 1024)
         "Gi" (* 1024 1024 1024)}})

(defn- parse-quantity [line resource]
  (when-let [[_ n unit] (re-find (re-pattern (str (name resource) "=(\\d+(?:\\.\\d+)?)([A-Za-z]*)(?:\\s|$)"))
                                 line)]
    (some->> (get-in units [resource unit])
             (* (parse-double n)))))

(defn- parse-node [line]
  (let [[_ node _] (str/split line #" " 3)]
    node))

(defn part2 [input]
  (->> (str/split-lines input)
       (map (fn [line]
              {:node (parse-node line)
               :mem (parse-quantity line :mem)}))
       (apply max-key :mem)))

(comment
  (part1 input)
  (part2 input))
