(ns pb-htmx.response-utils
  (:require [ring.util.response :as response]))

(defn ok [content]
  (-> content
      response/response))

(defn ok-html [content]
  (-> content
      ok
      (response/header "Content-Type" "text/html; charset=utf-8")))

(defn ok-redirect
  ([content]
   (ok-redirect "/" content))
  ([url content]
   (-> content
       (response/response)
       (response/header "HX-Redirect" url))))

