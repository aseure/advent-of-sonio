(ns aoc.day09.claude
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def input (slurp (io/resource "aoc/day09/input.txt")))

(defn parse [input]
  (map parse-long (str/split-lines input)))

(defn- high? [cpu] (> cpu 80))
(defn- low? [cpu] (< cpu 70))

(def ^:private transitions
  {:ok    {:counts? high? :needed 5 :to :alert}
   :alert {:counts? low?  :needed 3 :to :ok}})

(defn- step [{:keys [state streak] :as monitor} cpu]
  (let [{:keys [counts? needed to]} (transitions state)]
    (cond
      (not (counts? cpu))     (assoc monitor :streak 0)
      (< (inc streak) needed) (update monitor :streak inc)
      :else                   (cond-> (assoc monitor :state to :streak 0)
                                (= :alert to) (update :alerts inc)))))

(def ^:private initial-monitor
  {:state :ok :streak 0 :alerts 0})

(defn part1 [input]
  (count (filter high? (parse input))))

(defn part2 [input]
  (:alerts (reduce step initial-monitor (parse input))))

(comment
  (part1 input)
  (part2 input))
