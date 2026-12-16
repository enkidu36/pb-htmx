(ns pb-htmx.middleware
  (:require
   [hiccup2.core :as h]
   [reitit.ring.middleware.exception :as exception]
   [pb-htmx.response-utils :as r]
   [pb-htmx.db :as db]
   [pb-htmx.layout :refer [layout]]))

(defn wrap-layout [handler title]
  (fn [request]
    (when-let [response (handler request)]
      (if (map? response)
        response
        (-> (#'layout title response)
            h/html
            str
            r/ok-html)))))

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


;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
;; --- Validation & Exception Middleware ---
;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
(def field-messages
  {:name     "Please enter your full name."
   :email    "Please enter a valid email address."
   :birthday "Please select a valid birthday."})

(def constraint-messages
  {"user_profile_email_unique" "An account with this email already exists."})

(defn format-coercion-errors [e]
  (let [problems   (get-in (ex-data e) [:problems :clojure.spec.alpha/problems])
        bad-fields (->> problems
                        (map (fn [{:keys [in path]}]
                               (or (first in) (last path))))
                        (filter field-messages)
                        distinct)]
    (if (seq bad-fields)
      [:div.error-message
       [:ul
        (for [field bad-fields]
          [:li (get field-messages field)])]]
      [:div.error-message "Please check your inputs and try again."])))

(defn handle-psql-exception [^org.postgresql.util.PSQLException e _request]
  (let [sql-state  (.getSQLState e)
        constraint (some-> (.getServerErrorMessage e) .getConstraint)
        friendly   (or (get constraint-messages constraint)
                       (when (= "23505" sql-state)
                         "This record already exists."))]
    (if friendly
      {:status 200
       :headers {"Content-Type" "text/html; charset=utf-8"}
       :body (str (h/html [:div.error-message [:ul [:li friendly]]]))}
      (do
        (.printStackTrace e)
        {:status 500
         :headers {"Content-Type" "text/plain; charset=utf-8"}
         :body (ex-message e)}))))

(def coercion-exception-middleware
  (exception/create-exception-middleware
   {:reitit.coercion/request-coercion
    (fn [e _request]
      {:status 200
       :headers {"Content-Type" "text/html; charset=utf-8"}
       :body (str (h/html (format-coercion-errors e)))})

    org.postgresql.util.PSQLException
    handle-psql-exception

    ::exception/default
    (fn [e _request]
      (.printStackTrace e)
      {:status 500
       :headers {"Content-Type" "text/plain; charset=utf-8"}
       :body (or (ex-message e) (str e))})}))

