<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useAuth } from '@okta/okta-vue'

type HistorieEintrag = {
  id: number
  betrag: number
  restBudget: number
  datum: string
}

const baseUrl = import.meta.env.VITE_APP_BACKEND_BASE_URL
const $auth = useAuth()
const email = ref('')   // E-Mail des eingeloggten Nutzers, wird in onMounted gefüllt

const historie = ref<HistorieEintrag[]>([]) // alle bisherigen Abzüge

// Alle Abzüge dieses Nutzers vom Backend holen (neueste zuerst)
function requestHistorie(): void {
  axios
    .get<HistorieEintrag[]>(`${baseUrl}/api/budget/historie?owner=${email.value}`)
    .then((response) => (historie.value = response.data))
    .catch((e) => console.log(e))
}

// Datum lesbar machen, z. B. "17.12.2026, 17:45"
function formatDatum(datum: string): string {
  return new Date(datum).toLocaleString('de-DE', { dateStyle: 'medium', timeStyle: 'short' })
}

// Die Komponente holt sich die E-Mail selbst, dann braucht sie nichts vom View
onMounted(async () => {
  const user = await $auth.getUser()   // warten, bis Okta den Nutzer liefert
  if (user.email) {                    // nur wenn es eine E-Mail gibt
    email.value = user.email
  }
  requestHistorie()
})
</script>

<template>
  <!-- Historie der Abzüge -->
  <div>
    <!-- fs-2xl = gleich groß wie die Überschrift "Budget" -->
    <h2 class="fs-2xl mb-5">Historie</h2>
    <p v-if="historie.length === 0" class="fg-3">Noch keine Abzüge.</p>

    <!-- list-group = Liste mit Linien zwischen den Einträgen -->
    <ul v-else class="list-group">
      <li
        v-for="h in historie"
        :key="h.id"
        class="list-group-item d-flex justify-content-between align-items-center"
      >
        <div>
          <div class="fg-danger fw-semibold">− {{ h.betrag.toFixed(2) }} €</div>
          <small class="fg-3">{{ formatDatum(h.datum) }}</small>
        </div>
        <span class="badge bg-secondary">Rest: {{ h.restBudget.toFixed(2) }} €</span>
      </li>
    </ul>
  </div>
</template>
