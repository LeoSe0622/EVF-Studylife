import './assets/main.css'

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import OktaVue from "@okta/okta-vue";
import { oktaAuth } from './okta'

//const app = createApp(App)
const app = createApp(App)
//KI-Hinweis: Für die Einbindung von Okta wurde KI deutlich zur Unterstützung verwendet um es sinnvoll einzurichten!
app.use(OktaVue, {
  oktaAuth,
  onAuthRequired: () => { // wenn zugrifen auf eine geschütze Seite ohne das man eingeloggt ist wird man automatisch zur Loginseite weitergeleitet
    router.push('/login')
  },
  onAuthResume: () => {   // wenn login nicht abgeschlossen wird man auch zur Loginseite geschickt
    router.push('/login')
  } })

app.use(router) //router in app einbauen

app.mount('#app')  // app wird dann mit router und Okta in die Seite eingebaut
