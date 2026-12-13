(ns pb-htmx.layout
  (:require [hiccup2.core :as h]
            [pb-htmx.icons :as icons]))

(defn nav-li
  "Create navigation page links. 
   Checks the title and sets active class if matches link name. "
  [path name title]
  (let [list-item  (if (= name title) [:li.active] [:li])]
    (conj list-item [:a {:hx-get path :hx-target "body" :hx-replace-url "true"} name])))

(defn user-menu [user-name]
  [:li.dropdown
   [:details.dropdown-details
    [:summary.dropbtn
     icons/user
     [:span.arrow " ▾ "]
     [:span user-name]]
    [:menu.dropdown-menu
     [:li [:a {:hx-get "/" :hx-target "body" :hx-replace-url "true"} "Settings"]]
     [:li [:a {:hx-get "/" :hx-target "body" :hx-replace-url "true"} "About"]]
     [:li [:button {:hx-get "/create-profile"
                    :hx-target "#app-modal-body"
                    :hx-swap "outerHTML"
                    :hx-on:click "closeDetails(event)"
                    :command "show-modal"
                    :commandfor "app-modal"} "Create Profile"]]]]])

(defn create-profile [_]
  [:section.create-profile
   [:h2 "Create Profile"]
   [:form
    [:p
     [:label {:for "fullname"} "Full Name"]
     [:input {:name "fullname" :type "text" :placeholder "Enter first name and last name" :required "required"}]]
    [:p
     [:label {:for "email"} "Email"]
     [:input {:name "email" :type "email" :placeholder "Enter email address" :required "required" }]]
    [:button {:type "Submit"} "Save Profile"]]])

(defn app-modal []
  [:dialog#app-modal {:style {:padding "16px"}}
   [:div#app-modal-body "Loading ..."]
   [:button {:command "close" :commandfor "app-modal"} "Close"]])

(defn layout [title content]
  (h/raw "<!DOCTYPE html>")
  [:html {:lang "en"}
   [:head
    [:meta {:charset "UTF-8"}]
    [:meta {:name "viewport" :content "width=device-width, initial-scale=1"}]
    [:title title]
    [:link {:rel "preconnect" :href "https://fonts.googleapis.com"}]
    [:link {:rel "preconnect" :href "https://fonts.gstatic.com" :crossorigin ""}]
    [:link {:rel "stylesheet" :href "https://fonts.googleapis.com/css2?family=IBM+Plex+Sans:wght@400;500;600;700&family=Inter:wght@400;500;600;700&display=swap"}]
    [:link {:rel "stylesheet" :href "/public/css/style.css"}]
    [:script {:src "/public/htmx.min.js"}]
    [:script {:src "/public/script.js" :defer "true"}]]
   [:body
    [:header.navbar

     [:nav
      [:menu.nav-links
       [:li icons/app-logo]
       (nav-li "/" "Home" title)
       (nav-li "/calendar" "Calendar" title)
       (nav-li "/dashboard" "Dashboard" title)
       (nav-li "/atp" "ATP" title)

       (user-menu "Joseph Savoie")

       [:li icons/messages]
       [:li icons/bell]
       [:li icons/full-screen]]]]

    content

    (app-modal)]])
