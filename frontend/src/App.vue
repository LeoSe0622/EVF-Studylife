<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
import HelloWorld from './components/HelloWorld.vue'
import 'bootstrap/dist/css/bootstrap.min.css'
import 'bootstrap/dist/js/bootstrap.bundle.min.js'
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useAuth } from '@okta/okta-vue'

const $auth = useAuth()
const $route = useRoute()
const authenticated = ref(false)

//KI-Hinweis: Für die Einbundung von Okata wurde KI verwendet um es sinnvoll und sicher einzubinden.
// fragt Okta, ob gerade jemand eingeloggt ist, und speichert das Ergebnis
async function isAuthenticated () {
  authenticated.value = await $auth.isAuthenticated()
}

// bei jedem Seitenwechsel neu prüfen
watch(() => $route.path, isAuthenticated)

onMounted(async () => {
  await isAuthenticated()
})

async function logout () {
  await $auth.signOut()
}
</script>

<template>
  <!-- NEU: Banner. bg-subtle-success = hellgrün, data-bs-theme="light" = im Banner gilt der helle Modus,
       damit Links und Logo dunkel und gut lesbar sind. rounded-4 = runde Ecken,
       p-5 = Innenabstand, mb-9 = Abstand nach unten, shadow-sm = leichter Schatten -->
  <header class="bg-subtle-success rounded-4 p-5 mb-9 shadow-sm" data-bs-theme="light">
    <div class="wrapper">
      <!-- großer Titel ist gleichzeitig der Link zur Startseite -->
      <RouterLink to="/"><HelloWorld msg="EVF-Studylife" /></RouterLink>
      <!-- div statt nav, weil eine nav nicht in einer nav stehen soll -->
      <div v-if="$route.path !== '/'">
        <!-- NEU: bg-transparent statt bg-1, damit kein weißer Streifen über dem Banner liegt -->
        <nav class="navbar navbar-expand bg-transparent fg-2">
          <div class="container-fluid">
            <ul class="navbar-nav  flex-wrap">
              <li class="nav-item"><RouterLink class="nav-link"  to="/GList">Einkaufsliste</RouterLink></li>
              <li class="nav-item"><RouterLink class="nav-link"  to="/Dashboard">Dashboard</RouterLink></li>
              <li class="nav-item"><RouterLink class="nav-link"  to="/Stocklist">Vorratsliste</RouterLink></li>
              <li class="nav-item"><RouterLink class="nav-link"  to="/Fokus">Fokusmode</RouterLink></li>
              <li class="nav-item" v-if="!authenticated"><RouterLink class="nav-link" to="/login">Login</RouterLink></li>
              <li class="nav-item" v-else><a class="nav-link" href="#" @click.prevent="logout">Logout</a></li>
            </ul>
          </div>
        </nav>

      </div>
    </div>

    <img alt="EVF-Studylife Logo" class="logo" src="@/assets/MainLogo.svg" width="200" height="150" />
  </header>

  <RouterView />
</template>

<style scoped>
header {
  display: flex; /* nav und logo nebeneinander */
  flex-wrap: wrap; /* wenn nicht beiden nebeneinander geht dann untereinander */
  align-items: flex-start; /* regelt höhe der objekte */
}

.wrapper {    /* nimmt allen platz ein außer den den das logo bruacht */
  flex: 1;
}

</style>

