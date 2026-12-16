(ns pb-htmx.core
  (:require [ring.adapter.jetty :refer [run-jetty]]
            [pb-htmx.db :as db]
            [pb-htmx.app :refer [app]])
  (:gen-class)) 

(def datasource-options
  {:allow-pool-suspension false
   :auto-commit           true
   :read-only             false
   :connection-timeout    30000
   :validation-timeout    5000
   :idle-timeout          600000
   :max-lifetime          1800000
   :minimum-idle          10
   :maximum-pool-size     10
   :pool-name             "db-pool"
   :adapter               "postgresql"
   :database-name         "training"
   :server-name           "localhost"
   :port-number           5432
   :register-mbeans       false})

(def server-options
  {:port 3000
   :join? false})

(defonce server (atom nil))

(defn stop-server []
  (when-let [srv @server]
    (.stop srv)
    (reset! server nil)
    (println "Server stopped."))
  (db/stop-pool!))

(defn start-server []
  (stop-server)
  (db/start-pool! datasource-options)
  (reset! server (run-jetty #'app server-options))
  (println "Starting server on port:" (server-options :port)))

(defn -main [& _args]
  (.addShutdownHook (Runtime/getRuntime)
                    (Thread. ^Runnable stop-server))
  (start-server))

(comment
  (start-server)
  (stop-server))
