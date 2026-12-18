<script setup lang="ts">
import { RouterLink } from 'vue-router'
</script>

<template>
  <!-- page = schwarze Box wie bei der Vorratsliste, data-bs-theme="dark" = Bootstrap dunkel -->
  <div class="page" data-bs-theme="dark">
    <div class="container py-4">

      <!-- ========== 1. Begrüßung ========== -->
      <!-- bg-body-tertiary = dunkelgrauer Kasten (wegen dark-Theme), p-5 = viel Innenabstand -->
      <div class="bg-body-tertiary rounded-3 p-5 mb-5">
        <h1 class="display-5 fw-bold">
          Willkommen bei <span class="text-success">EVF-Studylife</span>
        </h1>
        <p class="lead mb-4">
          Budget, Einkauf, Vorrat und Lernen an einem Ort.
          Wir zeigen dir Schritt für Schritt, wie es geht.
        </p>
        <!-- Wer nicht eingeloggt ist, wird automatisch zum Login geschickt -->
        <RouterLink to="/Dashboard" class="btn btn-success btn-lg">Zum Dashboard</RouterLink>
      </div>

      <!-- ========== 2. Probleme ========== -->
      <h2 class="mb-4">Kommt dir das bekannt vor?</h2>

      <!-- row + col-md-4 = drei Spalten nebeneinander, g-4 = Abstand dazwischen -->
      <div class="row g-4 mb-5">
        <div class="col-md-4">
          <!-- h-100 = alle Kästen gleich hoch -->
          <div class="border rounded-3 p-4 h-100">
            <p class="fs-5">Reicht dein Geld nicht bis Monatsende?</p>
            <RouterLink to="/Dashboard" class="btn btn-outline-success btn-sm">Budget planen</RouterLink>
          </div>
        </div>
        <div class="col-md-4">
          <div class="border rounded-3 p-4 h-100">
            <p class="fs-5">Vergisst du im Laden, was du brauchst?</p>
            <RouterLink to="/GList" class="btn btn-outline-success btn-sm">Einkaufsliste schreiben</RouterLink>
          </div>
        </div>
        <div class="col-md-4">
          <div class="border rounded-3 p-4 h-100">
            <p class="fs-5">Keine Ahnung, was in deinem Kühlschrank ist?</p>
            <RouterLink to="/Stocklist" class="btn btn-outline-success btn-sm">Vorrat ansehen</RouterLink>
          </div>
        </div>
      </div>

      <!-- ========== 3. So funktioniert's ========== -->
      <h2 class="mb-4">So funktioniert's</h2>

      <!-- col-md-6 col-lg-3 = Tablet: 2 nebeneinander, großer Bildschirm: 4 nebeneinander -->
      <div class="row g-4 mb-5">
        <div class="col-md-6 col-lg-3">
          <div class="bg-body-tertiary rounded-3 p-4 h-100">
            <!-- große grüne Zahl -->
            <p class="display-6 fw-bold text-success mb-1">1</p>
            <h3 class="h5">Budget festlegen</h3>
            <p>Trag im Dashboard ein, wie viel Geld du diesen Monat einplanst.</p>
          </div>
        </div>
        <div class="col-md-6 col-lg-3">
          <div class="bg-body-tertiary rounded-3 p-4 h-100">
            <p class="display-6 fw-bold text-success mb-1">2</p>
            <h3 class="h5">Einkaufsliste schreiben</h3>
            <p>Schreib auf, was du brauchst. Mit ★ speicherst du Favoriten.</p>
          </div>
        </div>
        <div class="col-md-6 col-lg-3">
          <div class="bg-body-tertiary rounded-3 p-4 h-100">
            <p class="display-6 fw-bold text-success mb-1">3</p>
            <h3 class="h5">Einkauf abschließen</h3>
            <p>Hak ab, was du gekauft hast. Die Artikel kommen in den Vorrat, die Kosten werden vom Budget abgezogen.</p>
          </div>
        </div>
        <div class="col-md-6 col-lg-3">
          <div class="bg-body-tertiary rounded-3 p-4 h-100">
            <p class="display-6 fw-bold text-success mb-1">4</p>
            <h3 class="h5">Aus dem Vorrat kochen</h3>
            <p>In der Vorratsliste bekommst du einen Rezeptvorschlag aus dem, was du hast.</p>
          </div>
        </div>
      </div>

      <!-- ========== 4. Alle Bereiche ========== -->
      <h2 class="mb-4">Deine Bereiche</h2>

      <div class="row g-4 mb-5">
        <div class="col-md-6 col-lg-3">
          <div class="border rounded-3 p-4 h-100">
            <h3 class="h5">💶 Dashboard</h3>
            <p>Budget festlegen und Ausgaben in der Historie sehen.</p>
            <RouterLink to="/Dashboard" class="btn btn-success w-100">Öffnen</RouterLink>
          </div>
        </div>
        <div class="col-md-6 col-lg-3">
          <div class="border rounded-3 p-4 h-100">
            <h3 class="h5">🛒 Einkaufsliste</h3>
            <p>Artikel aufschreiben, abhaken und Favoriten speichern.</p>
            <RouterLink to="/GList" class="btn btn-success w-100">Öffnen</RouterLink>
          </div>
        </div>
        <div class="col-md-6 col-lg-3">
          <div class="border rounded-3 p-4 h-100">
            <h3 class="h5">🥫 Vorratsliste</h3>
            <p>Sehen, was du zu Hause hast, und Rezepte bekommen.</p>
            <RouterLink to="/Stocklist" class="btn btn-success w-100">Öffnen</RouterLink>
          </div>
        </div>
        <div class="col-md-6 col-lg-3">
          <div class="border rounded-3 p-4 h-100">
            <h3 class="h5">🎯 Fokusmode</h3>
            <p>To-Dos abhaken und mit dem Timer lernen.</p>
            <RouterLink to="/Fokus" class="btn btn-success w-100">Öffnen</RouterLink>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<style scoped>
/* schwarze Box wie in StockList.vue */
.page {
  background-color: #121212;
  color: #ffffff;
  font-family: Arial, sans-serif;
  min-height: 100vh;
  padding: 20px;
  box-sizing: border-box;
}
</style>
//
