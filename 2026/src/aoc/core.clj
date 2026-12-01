(ns aoc.core
  (:require [aoc.input :as input]))

(defn- parse-args [[day part path]]
  {:day (parse-long day)
   :part (parse-long part)
   :path path})

(defn- resolve-solver [day part]
  (let [sym (symbol (format "aoc.day%02d" day) (str "part" part))]
    (or (requiring-resolve sym)
        (throw (ex-info (str "No solver found: " sym) {:symbol sym})))))

(defn- load-input [{:keys [day path]}]
  (if path
    (input/read-input day path)
    (input/read-input day)))

(defn- solve [{:keys [day part] :as args}]
  (let [solver (resolve-solver day part)
        input (load-input args)
        start (System/nanoTime)
        answer (solver input)
        elapsed-ms (/ (- (System/nanoTime) start) 1e6)]
    (println (format "Day %02d, part %d: %s" day part answer))
    (println (format "(%.1f ms)" elapsed-ms))))

(defn -main [& args]
  (if (< (count args) 2)
    (println "Usage: clojure -M:run <day> <part> [input-file]")
    (solve (parse-args args)))
  (shutdown-agents))
