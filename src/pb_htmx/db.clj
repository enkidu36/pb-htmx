(ns pb-htmx.db
  (:require [hikari-cp.core :as hikari]
            [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]
            [honey.sql :as sql]))

(defonce datasource (atom nil))

(defn start-pool! [options]
  (when-not @datasource
    (reset! datasource (hikari/make-datasource options))
    (println "Database pool started.")))

(defn stop-pool! []
  (when-let [ds @datasource]
    (hikari/close-datasource ds)
    (reset! datasource nil)
    (println "Database pool closed.")))

(def jdbc-opts {:builder-fn rs/as-unqualified-kebab-maps})
  
(defn execute! [connectable query-map]
  (jdbc/execute! connectable (sql/format query-map) jdbc-opts))

(defn execute-one! [connectable query-map]
  (jdbc/execute-one! connectable (sql/format query-map) jdbc-opts))
