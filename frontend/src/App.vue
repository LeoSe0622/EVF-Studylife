<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
import HelloWorld from './components/HelloWorld.vue'
import { Collapse } from 'bootstrap'
import 'bootstrap/dist/css/bootstrap.min.css'
import 'bootstrap/dist/js/bootstrap.bundle.min.js'

</script>

<template>
  <head> EVF-Studylife </head>

  <header>
    <div class="wrapper">
      <HelloWorld msg="EVF-Studylife" />
      <nav v-if="$route.path !== '/'">
        <nav class="navbar navbar-expand bg-1 fg-2">
          <div class="container-fluid">
            <RouterLink class="navbar-brand" to="/">EVF-Studylife</RouterLink>
            <ul class="navbar-nav">
              <li class="nav-item"><RouterLink class="nav-link" active-class="active" to="/GList">Einkaufsliste</RouterLink></li>
              <li class="nav-item"><RouterLink class="nav-link" active-class="active" to="/Dashboard">Dashboard</RouterLink></li>
              <li class="nav-item"><RouterLink class="nav-link" active-class="active" to="/Stocklist">Vorratsliste</RouterLink></li>
              <li class="nav-item"><RouterLink class="nav-link" active-class="active" to="/Fokus">Fokusmode</RouterLink></li>
            </ul>
          </div>
        </nav>

      </nav>
    </div>

    <img alt="Vue logo" class="logo" src="@/assets/MainLogo.svg" width="200" height="150" />
  </header>

  <RouterView />
</template>

<style scoped>
header {
  line-height: 1;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

nav,


.logo {
  display: block;
}

</style>

