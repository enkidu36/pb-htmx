(ns pb-htmx.layout
  (:require [hiccup2.core :as h]
            [pb-htmx.icons :as icons]
            [pb-htmx.response-utils :refer [ok-redirect]]
            [pb-htmx.store :refer [app-ctx]]
            [pb-htmx.views.landing :refer [landing]]))


(defn sign-out [_]
  (reset! app-ctx nil)
  (ok-redirect ""))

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
     [:li [:a {:hx-get "/sign-out"} "Sign Out"]]
     [:li [:button {:hx-get "/create-profile"
                    :hx-target "#app-modal-body"
                    :hx-swap "outerHTML"
                    :hx-on:click "closeDetails(event)"
                    :command "show-modal"
                    :commandfor "app-modal"} "Create Profile"]]]]])
(defn nav-links
  "Create navigation page links. 
   Checks the title and sets active class if matches link name. "
  [path name title]
  (let [list-item  (if (= name title) [:li.active] [:li])]
    (conj list-item [:a {:hx-get path :hx-target "body" :hx-replace-url "true"} name]))
  )
(defn app-modal []
  [:dialog#app-modal {:style {:padding "16px"}}
   [:div#app-modal-body "Loading ..."]
   [:button {:command "close" :commandfor "app-modal"} "Close"]])

(defn header-navbar [title]
  [:header.navbar

      [:nav
       [:menu.nav-links
        [:li icons/app-logo]
        
        (when @app-ctx
          (h/html 
              (nav-links "/" "Home" title)
              (nav-links "/calendar" "Calendar" title)
              (nav-links "/dashboard" "Dashboard" title)
              (nav-links "/atp" "ATP" title)
             
            
              (user-menu  (:name @app-ctx))

              [:li icons/messages]
              [:li icons/bell]
              [:li icons/full-screen]))]]])

(defn layout [title content]
  (list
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

     (header-navbar title)

     (if @app-ctx
       content
       (landing) )

     (app-modal)]]))
