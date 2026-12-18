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
  const userClaims = await $auth.getUser()
  email.value = userClaims.email ? userClaims.email.toString() : ''
  requestArtikel()
})))

</script>

<template>
  <!-- data-bs-theme="dark" = Bootstrap-Elemente im dunklen Design -->
  <div class="page" data-bs-theme="dark">
    <h1>Vorratsliste</h1>

    <!-- btn btn-success = grüner Button, mb-3 = Abstand nach unten -->
    <button class="btn btn-success mb-3" @click="requestArtikel()">Liste laden</button>

    <!-- table-striped = jede zweite Zeile etwas heller -->
    <table class="stock-table table table-striped">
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
          <button class="btn btn-danger btn-sm" @click="eintragLoeschen(e.id)">Löschen</button>
        </td>
      </tr>
      </tbody>
    </table>
    <RezeptVorschlag/>
  </div>
</template>

<style scoped>
.page {
  background-color: #121212;
  color: #ffffff;
  font-family: Arial, sans-serif;
  min-height: 100vh;
  padding: 20px;
  box-sizing: border-box;
}
h1 {
  font-size: 3em;
  margin: 0 0 30px 0;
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
