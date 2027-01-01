<template>
  <div class="login">
    <div id="okta-signin-container"></div>
  </div>
</template>

<script setup lang="ts">
import {onMounted, onUnmounted} from 'vue'
import '@okta/okta-signin-widget/css/okta-sign-in.min.css'
import { oktaSignIn } from '../okta'

// Seite wird geöffnet: Formular in das leere div einsetzen
onMounted(() => {
  oktaSignIn.showSignInAndRedirect({ el: '#okta-signin-container' })
})

// Seite wird verlassen: Formular wieder entfernen
onUnmounted(() => {
  oktaSignIn.remove()
})
</script>
