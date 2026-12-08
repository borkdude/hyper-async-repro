(ns repro
  (:require [hyper.core :as h]))

(def fruits ["apple" "banana" "cherry" "grape" "mango"])

(defn search [q]
  (println "fetch for q =" (pr-str q))
  (Thread/sleep 300)
  {:q q :rows (filterv #(.contains ^String % q) fruits)})

(defn page [_]
  (let [q* (h/tab-cursor :q "")]
    ;; The render takes its state snapshot before this sleep.
    (Thread/sleep 1000)
    [:div
     [:p "Type to search: "
      ;; Types "an" into the box on load, during the first SSE render's sleep.
      [:input {:data-on:input (h/action (println "action: q ->" (pr-str $value))
                                        (reset! q* $value))
               :data-init__delay.300ms (h/expr (set! (.-value el) "an")
                                               (h/action (println "action: q -> \"an\"")
                                                         (reset! q* "an")))}]]
     (h/async {:key :results} [q*]
              (search (or @q* ""))
              {:keys [status result]}
              [:div
               [:p "status: " (name status) ", results for: " (pr-str (:q result))]
               [:ul (for [r (:rows result)] [:li r])]])]))

(def app
  (h/create-handler [["/" {:name :home :get page}]]))

(defn -main [& _]
  (h/start! app {:port 3000})
  (println "Open http://localhost:3000")
  @(promise))
