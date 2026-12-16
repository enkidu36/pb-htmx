(ns pb-htmx.store
  (:require [clojure.spec.alpha :as s]
            [clojure.string :as str]
            [honey.sql :as sql]
            [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]
            [pb-htmx.response-utils :refer [ok-redirect]])
  (:import [java.time LocalDate]))

(def email-regex #"^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,63}$")
(def date-regex #"^\d{4}-\d{2}-\d{2}$")

(s/def ::name (s/and string? #(not (str/blank? %))))
(s/def ::email (s/and string? #(re-matches email-regex %)))
(s/def ::birthday (s/and string? #(re-matches date-regex %)))

(s/def ::profile-form
  (s/keys :req-un [::name ::email ::birthday]))

(defonce app-ctx (atom nil))

(defn save-profile [{:keys [db] {:keys [form]} :parameters}]
  (let [profile       (update form :birthday #(LocalDate/parse %))
        query         (sql/format {:insert-into :user-profile
                                   :values      [profile]
                                   :returning   [:*]})
        saved-profile (jdbc/execute-one! (or (:datasource db) db)
                                         query
                                         {:builder-fn rs/as-unqualified-lower-maps})]
    (reset! app-ctx saved-profile)
    (ok-redirect "/" "")))



