<template>
  <div class="login">
    <div id="okta-signin-container"></div>
  </div>
</template>

<script lang="ts">
import { defineComponent } from 'vue'
import '@okta/okta-signin-widget/css/okta-sign-in.min.css'
import { oktaSignIn } from '../okta'

export default defineComponent({
  name: 'LoginView',
  mounted: function () {
    this.$nextTick(function () {
      oktaSignIn.showSignInAndRedirect(
        { el: '#okta-signin-container' }
      )
    })
  },
  unmounted () {
    // Remove the widget from the DOM on path change
    oktaSignIn.remove()
  }
})
</script>

<style scoped>

</style>
