(ns pb-htmx.views.calendar
  (:require [hiccup2.core :as h]))

(defn calendar [request]
  [:div {:style {:display "flex"
                 :flex-direction "row"
                 :justify-content "center"
                 :align-items "center"}}
   [:section {:style {:min-height "300px"
                      :display "flex"
                      :flex-direction "column"
                      :justify-content "space-around"
                      :align-items "flex-start"}}
    [:h1 "Calendar page contents"]
    [:p "Please complete all required(*) fields."]
    [:form {:action "/" :method "post"}   
     [:p
      [:label {:for "name"} "User name *: "]
      [:input#name {:type "text" :name "user_name" :required true} ]]
     [:p
      [:label {:for "mail"} "Email *: "]
      [:input#mail {:type "email" :name "user_email" :required true}]]
     [:p.button
      [:button {:type "submit"} "Submit your message"]]]]])
