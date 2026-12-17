import OktaSignIn from "@okta/okta-signin-widget";
import {OktaAuth} from "@okta/okta-auth-js";
// Abweichung von der Vorlesung: Die Okta-Konfiguration steht in einer eigenen Datei statt in main.ts.
// Sonst müsste Login.vue aus main.ts importieren, und main.ts lädt über den Router wieder Login.vue (Kreis-Import).
// Abweichung von der Vorlesung: Die Werte kommen aus den .env-Dateien statt fest im Code,
// damit lokal und auf Render automatisch die richtige URL benutzt wird.

// Abweichung von der Vorlesung: kein useClassicEngine: true, weil unsere Okta-Org
// die neue Identity Engine nutzt (Sign-In-Widget Version 7).
const oktaSignIn = new OktaSignIn({
  baseUrl: import.meta.env.VITE_OKTA_DOMAIN,
  clientId: import.meta.env.VITE_OKTA_CLIENT_ID,
  redirectUri: import.meta.env.VITE_FRONTEND_BASE_URL + '/login/callback',
  authParams: {
    pkce: true,
    issuer: import.meta.env.VITE_OKTA_DOMAIN + '/oauth2/default',
    display: 'page',
    scopes: ['openid', 'profile', 'email']
  }
})

const oktaAuth = new OktaAuth({
  issuer: import.meta.env.VITE_OKTA_DOMAIN + '/oauth2/default',
  clientId: import.meta.env.VITE_OKTA_CLIENT_ID,
  redirectUri: import.meta.env.VITE_FRONTEND_BASE_URL + '/login/callback',
  scopes: ['openid', 'profile', 'email']
})

export { oktaAuth, oktaSignIn }
