(ns aoc.input
  (:require [clojure.java.io :as io]))

(defn default-path [day]
  (format "inputs/day%02d.txt" day))

(defn read-input
  ([day] (read-input day (default-path day)))
  ([_day path]
   (let [file (io/file path)]
     (when-not (.exists file)
       (throw (ex-info (str "Input file not found: " path) {:path path})))
     (slurp file))))
