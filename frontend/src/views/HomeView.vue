<script setup lang="ts">
import { RouterLink } from 'vue-router'
</script>

<template>
  <!-- page = schwarze Box wie auf den anderen Seiten, data-bs-theme="dark" = Bootstrap dunkel -->
  <div class="page" data-bs-theme="dark">
    <div class="container py-4">

      <!-- ========== 1. Begrüßung ========== -->
      <!-- bg-2 = dunkelgrauer Kasten, rounded-7 = runde Ecken wie die Karten, p-12 = viel Innenabstand, mb-12 = großer Abstand nach unten -->
      <div class="bg-2 rounded-7 p-12 mb-12">
        <!-- fs-5xl = sehr große Schrift, fg-success = grüne Schrift -->
        <h1 class="fs-5xl fw-bold mb-5">
          Willkommen bei <span class="fg-success">EVF-Studylife</span>
        </h1>
        <!-- fs-lg = etwas größerer Text, fg-2 = etwas hellere Schriftfarbe, mb-0 = kein Abstand nach unten -->
        <p class="fs-lg fg-2 mb-0">
          Budget, Einkauf, Vorrat und Lernen an einem Ort.
          Wir zeigen dir Schritt für Schritt, wie du startest.
        </p>
      </div>

      <!-- ========== 2. Probleme ========== -->
      <h2 class="mb-7">Kommt dir das bekannt vor?</h2>

      <!-- row = Zeile mit Spalten, g-7 = Abstand dazwischen. md:col-6 lg:col-3 = Tablet: 2 nebeneinander, großer Bildschirm: 4 -->
      <div class="row g-7 mb-12">
        <div class="md:col-6 lg:col-3">
          <!-- h-100 = alle Kästen gleich hoch, d-flex flex-column = Inhalt untereinander -->
          <div class="border rounded-7 p-7 h-100 d-flex flex-column">
            <p class="fs-lg">Reicht dein Geld nicht bis Monatsende?</p>
            <!-- mt-auto = Button rutscht ganz nach unten, align-self-start = Button nur so breit wie sein Text -->
            <RouterLink to="/Dashboard" class="btn btn-outline theme-success btn-sm mt-auto align-self-start">Budget planen</RouterLink>
          </div>
        </div>
        <div class="md:col-6 lg:col-3">
          <div class="border rounded-7 p-7 h-100 d-flex flex-column">
            <p class="fs-lg">Vergisst du im Laden, was du brauchst?</p>
            <RouterLink to="/GList" class="btn btn-outline theme-success btn-sm mt-auto align-self-start">Einkaufsliste schreiben</RouterLink>
          </div>
        </div>
        <div class="md:col-6 lg:col-3">
          <div class="border rounded-7 p-7 h-100 d-flex flex-column">
            <p class="fs-lg">Keine Ahnung, was in deinem Kühlschrank ist?</p>
            <RouterLink to="/Stocklist" class="btn btn-outline theme-success btn-sm mt-auto align-self-start">Vorrat ansehen</RouterLink>
          </div>
        </div>
        <div class="md:col-6 lg:col-3">
          <div class="border rounded-7 p-7 h-100 d-flex flex-column">
            <p class="fs-lg">Schweifst du beim Lernen ständig ab?</p>
            <RouterLink to="/Fokus" class="btn btn-outline theme-success btn-sm mt-auto align-self-start">Fokusmode starten</RouterLink>
          </div>
        </div>
      </div>

      <!-- ========== 3. Schritt für Schritt ========== -->
      <h2 class="mb-3">So nutzt du EVF-Studylife</h2>
      <p class="fg-2 mb-7">Geh die Schritte einfach der Reihe nach durch.</p>

      <div class="row g-7 mb-7">
        <div class="md:col-6 lg:col-3">
          <div class="bg-2 rounded-7 p-7 h-100 d-flex flex-column">
            <!-- große grüne Zahl -->
            <div class="fs-4xl fw-bold fg-success">1</div>
            <h3 class="h5">Budget festlegen</h3>
            <p class="fg-2">Trag im Dashboard ein, wie viel Geld du diesen Monat einplanst.</p>
            <RouterLink to="/Dashboard" class="btn btn-solid theme-success btn-sm mt-auto align-self-start">Zum Dashboard</RouterLink>
          </div>
        </div>
        <div class="md:col-6 lg:col-3">
          <div class="bg-2 rounded-7 p-7 h-100 d-flex flex-column">
            <div class="fs-4xl fw-bold fg-success">2</div>
            <h3 class="h5">Einkaufsliste schreiben</h3>
            <p class="fg-2">Schreib auf, was du brauchst. Mit ★ speicherst du Favoriten.</p>
            <RouterLink to="/GList" class="btn btn-solid theme-success btn-sm mt-auto align-self-start">Zur Einkaufsliste</RouterLink>
          </div>
        </div>
        <div class="md:col-6 lg:col-3">
          <div class="bg-2 rounded-7 p-7 h-100 d-flex flex-column">
            <div class="fs-4xl fw-bold fg-success">3</div>
            <h3 class="h5">Einkauf abschließen</h3>
            <p class="fg-2">Hak ab, was du gekauft hast. Die Artikel kommen in den Vorrat, die Kosten werden vom Budget abgezogen.</p>
            <RouterLink to="/GList" class="btn btn-solid theme-success btn-sm mt-auto align-self-start">Zur Einkaufsliste</RouterLink>
          </div>
        </div>
        <div class="md:col-6 lg:col-3">
          <div class="bg-2 rounded-7 p-7 h-100 d-flex flex-column">
            <div class="fs-4xl fw-bold fg-success">4</div>
            <h3 class="h5">Aus dem Vorrat kochen</h3>
            <p class="fg-2">In der Vorratsliste bekommst du einen Rezeptvorschlag aus dem, was du hast.</p>
            <RouterLink to="/Stocklist" class="btn btn-solid theme-success btn-sm mt-auto align-self-start">Zur Vorratsliste</RouterLink>
          </div>
        </div>
      </div>

      <!-- Hinweis auf den Fokusmode: d-flex = Text und Button nebeneinander, justify-content-between = Button ganz rechts -->
      <div class="border border-success rounded-7 p-7 mb-12 d-flex align-items-center justify-content-between gap-5">
        <p class="fs-lg mb-0">🎯 <strong>Zwischendurch lernen?</strong> Im Fokusmode planst du deine To-Dos und arbeitest mit Timer.</p>
        <RouterLink to="/Fokus" class="btn btn-solid theme-success">Zum Fokusmode</RouterLink>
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
