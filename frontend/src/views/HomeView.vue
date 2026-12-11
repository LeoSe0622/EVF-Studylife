<script setup lang="ts">
import Einkaufsliste from '@/components/Einkaufsliste.vue'
import {RouterLink} from "vue-router";

</script>

<template>

  <div class="container py-4">

    <!-- Begrüßung in einem hellgrauen Kasten: p-4 p-md-5 = Innenabstand, am Desktop größer. rounded-3 = runde Ecken -->
    <div class="bg-body-tertiary rounded-3 p-4 p-md-5 mb-5">
      <h1 class="display-5 fw-bold">Willkommen bei <span class="text-success">EVF-Studylife</span></h1>
      <p class="lead mb-4">EVF hilft dir alles zu Organisieren, von Einkauf für Vorrat bis zu deinen TODOS</p>
      <!-- btn-lg = großer Button -->
      <RouterLink to="/dashboard" class="btn btn-success btn-lg">Zum Dashboard</RouterLink>
    </div>

    <h2 class="mb-4">Deine Bereiche</h2>

    <div class="row g-3">
      <div class="col-md-4">
        <!-- w-100 = Button so breit wie die Spalte, py-3 = höher -->
        <RouterLink to="/GList" class="btn btn-outline-success w-100 py-3">Einkaufsliste</RouterLink>
      </div>
      <div class="col-md-4">
        <RouterLink to="/Stocklist" class="btn btn-outline-success w-100 py-3">Vorratsliste</RouterLink>
      </div>
      <div class="col-md-4">
        <RouterLink to="/Fokus" class="btn btn-outline-success w-100 py-3">Fokusmode</RouterLink>
      </div>
    </div>

    <h2 class="mb-4">Kommt dir das bekannt vor?</h2>

    <!-- row + col-md-4 = drei Spalten nebeneinander, auf dem Handy untereinander. g-4 = Abstand dazwischen -->
    <div class="row g-4 mb-5">
      <div class="col-md-4">
        <!-- border = Rahmen, h-100 = alle Kästen gleich hoch -->
        <div class="border rounded-3 p-4 h-100">Reicht dein Geld nicht bis Monatsende?</div>
      </div>
      <div class="col-md-4">
        <div class="border rounded-3 p-4 h-100">Fällt es dir schwer, dein Budget einzuhalten?</div>
      </div>
      <div class="col-md-4">
        <div class="border rounded-3 p-4 h-100">Keine Ahnung, was in deinem Kühlschrank ist?</div>
      </div>
    </div>

    <h2 class="mb-4">So funktioniert's</h2>

    <div class="row g-4 mb-5">
      <div class="col-md-6">
        <!-- große grüne Zahl -->
        <p class="display-6 fw-bold text-success mb-1">1</p>
        <h3 class="h5">Budget festlegen</h3>
        <p>Zu Monatsbeginn trägst du ein, wie viel Geld du einplanst.</p>
      </div>
      <div class="col-md-6">
        <p class="display-6 fw-bold text-success mb-1">2</p>
        <h3 class="h5">Einkaufsliste schreiben</h3>
        <p>TODO</p>
      </div>
    </div>

  </div>
</template>
<style>
body {
  margin: 0;
}
main {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

nav {
  display: flex;
  gap: 20px;
  padding: 20px;
}
.button {
  background-color: #1f4d3a;
  padding: 10px 20px;
  border-radius: 6px;
  text-decoration: none;
}
.karte {
  border: 1px solid gray;
  padding: 20px;
  margin-bottom: 20px;
  border-radius: 10px;
}
nav a {
  color: white;
}
</style>
