(ns pb-htmx.middleware
  (:require
   [hiccup2.core :as h]
   [pb-htmx.response-utils :as r]
   [pb-htmx.db :as db]
   [pb-htmx.layout :refer [layout create-profile]]))

(defn wrap-layout [handler title]
  (fn [request]
    (when-let [response (handler request)]
      ;; Use #'layout so layout edits reload without restarting
      (-> (#'layout title response)
          h/html
          str
          r/ok-html))))

(defn wrap-partial [handler]
  (fn [request]
    (when-let [response (handler request)]
      (-> response
          h/html
          str
          r/ok-html))))

(defn wrap-db [handler]
  (fn [request]
    (handler (assoc request :db @db/datasource))))
