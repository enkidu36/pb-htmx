(ns pb-htmx.views.landing
  (:require [hiccup2.core :as h]
            [pb-htmx.response-utils :refer [ok-redirect]]))

(defn create-profile []
  [:section.container
   [:h2 "Create Profile"]
   [:div#form-errors]
   [:form {:hx-post "/profile/save"
           :hx-target "#form-errors"
           :hx-swap "innerHTML"}
    [:p
     [:label {:for "name"} "Full Name"]
     [:input {:name "name" :type "text" :placeholder "Enter first name and last name" :required "required"}]]
    [:p
     [:label {:for "email"} "Email"]
     [:input {:name "email" :type "email" :placeholder "Enter email address" :required "required"}]]
    [:p
     [:label {:for "birthday"} "Birthday"]
     [:input {:name "birthday" :type "date" :placeholder "Enter/Select birthday" :required "required"}]]
    [:button {:type "submit"} "Save Profile"]]])


(defn landing []
  [:main.sign-in
   (create-profile)
   [:section ""]])
