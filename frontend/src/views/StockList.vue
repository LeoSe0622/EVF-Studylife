<script setup lang="ts">

import { ref,onMounted } from 'vue'
import axios from 'axios'
import { useAuth } from '@okta/okta-vue'
import RezeptVorschlag from "@/components/RezeptVorschlag.vue";

type Eintrag = {
  id: number
  menge: number
  artikel: { name: string }
}

const items = ref<Eintrag[]>([])
const baseUrl = import.meta.env.VITE_APP_BACKEND_BASE_URL


function requestArtikel(): void {
  axios
    .get<Eintrag[]>(`${baseUrl}/stockliste?owner=${email.value}`)
    .then((response) => (items.value = response.data))
    .catch((error) => console.log(error))
}

const $auth = useAuth()
const email = ref('')   // E-Mail des eingeloggten Nutzers, wird in onMounted gefüllt


// Eintrag löschen und danach die Liste neu laden
function eintragLoeschen(id: number): void {
  axios
    .delete(`${baseUrl}/eintrag/${id}`)
    .then(() => requestArtikel())
    .catch((error) => console.log(error))
}

// Liste automatisch laden, sobald die Komponente angezeigt wird
onMounted(((async () => {
  const user = await $auth.getUser()   // warten, bis Okta den Nutzer liefert
  if (user.email) {                    // nur wenn es eine E-Mail gibt
    email.value = user.email
  }
  requestArtikel()
})))

</script>

<template>
  <!-- data-bs-theme="dark" = Bootstrap-Elemente im dunklen Design -->
  <div class="page" data-bs-theme="dark">
    <!-- container py-4 = gleiche Breite und Abstände wie auf den anderen Seiten -->
    <div class="container py-4">
      <h1>Vorratsliste</h1>

      <!-- table-striped = jede zweite Zeile etwas heller, mt-9 = Abstand nach oben wie im Dashboard -->
      <table class="stock-table table table-striped mt-9">
        <thead>
        <tr>
          <th>Artikel</th><th>Menge</th><th></th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="e in items" :key="e.id">
          <td>{{ e.artikel.name }}</td>
          <td>{{ e.menge }}</td>
          <td>
            <button class="btn btn-solid theme-danger btn-sm" @click="eintragLoeschen(e.id)">Löschen</button>
          </td>
        </tr>
        </tbody>
      </table>
      <RezeptVorschlag/>
    </div>
  </div>
</template>

<style scoped>
.page {
  background-color: #121212;
  color: #ffffff;
  min-height: 100vh;
  box-sizing: border-box;
}
.stock-table {
  width: 100%;
  border-collapse: collapse;
}
.stock-table th {
  border-bottom: 2px solid #555555;
  padding: 10px;
  text-align: left;
}
</style>
