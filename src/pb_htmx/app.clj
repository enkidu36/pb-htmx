(ns pb-htmx.app
  (:require
   [hiccup2.core :as h]
   [reitit.ring :as ring]
   [reitit.ring.middleware.exception :as exception]
   [reitit.ring.middleware.parameters :refer [parameters-middleware]]
   [ring.middleware.keyword-params :refer [wrap-keyword-params]]
   [ring.middleware.reload :refer [wrap-reload]]
   [ring.middleware.refresh :refer [wrap-refresh]]
   [reitit.coercion.spec]
   [reitit.ring.coercion :as rrc]
   [pb-htmx.layout :refer [layout sign-out]]
   [pb-htmx.middleware :refer [wrap-db wrap-layout wrap-partial coercion-exception-middleware]]
   [pb-htmx.views.home :refer [home]]
   [pb-htmx.views.calendar :refer [calendar]]
   [pb-htmx.views.dashboard :refer [dashboard]]
   [pb-htmx.views.atp :refer [atp]]
   [pb-htmx.views.sandbox :refer [sandbox]]
   [pb-htmx.store :as store :refer [save-profile]]))


(defn create-app []
  (ring/ring-handler
   (ring/router
    [
     ["/" {:get #'home
           :middleware [[wrap-layout "Home"]]}]
     ["/sandbox" {:get #'sandbox
                  :middleware [[wrap-layout "Sandbox"]]}]
     ["/calendar" {:get #'calendar
                   :middleware [[wrap-layout "Calendar"]]}]
     ["/dashboard" {:get #'dashboard
                    :middleware [[wrap-layout "Dashboard"]]}]
     ["/atp" {:get #'atp
              :middleware [[wrap-layout "ATP"]]}]
     ["/sign-out" {:get #'sign-out}]

     ["/profile/save" {:post {:parameters {:form ::store/profile-form}
                              :handler #'save-profile}}]

     ["/public/*" (ring/create-file-handler {:root "resources/public"})]]
    {:data {:coercion reitit.coercion.spec/coercion
            :middleware [parameters-middleware
                         wrap-keyword-params
                         coercion-exception-middleware
                         rrc/coerce-request-middleware]}})
   (ring/create-default-handler)))

(def app
  (-> (fn [req] ((create-app) req))
      (wrap-reload {:dirs ["src"]})
      (wrap-refresh ["src" "resources"])
      (wrap-db)))
