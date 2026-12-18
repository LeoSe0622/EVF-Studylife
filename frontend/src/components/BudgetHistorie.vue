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
  const userClaims = await $auth.getUser()
  email.value = userClaims.email ? userClaims.email.toString() : ''
  requestHistorie()
})
</script>

<template>
  <!-- Historie der Abzüge -->
  <div>
    <!-- fs-2 = gleich groß wie die Überschrift "Budget" -->
    <div class="fs-2 mb-3">Historie</div>

    <p v-if="historie.length === 0" class="text-muted">Noch keine Abzüge.</p>

    <!-- list-group = Liste mit Linien, py-3 = höhere Einträge -->
    <ul v-else class="list-group">
      <li
        v-for="h in historie"
        :key="h.id"
        class="list-group-item d-flex justify-content-between align-items-center py-3"
      >
        <div>
          <div class="text-danger fw-semibold">− {{ h.betrag.toFixed(2) }} €</div>
          <small class="text-muted">{{ formatDatum(h.datum) }}</small>
        </div>
        <span class="badge bg-secondary">Rest: {{ h.restBudget.toFixed(2) }} €</span>
      </li>
    </ul>
  </div>
</template>
