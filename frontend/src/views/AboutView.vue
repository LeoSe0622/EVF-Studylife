<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useAuth } from '@okta/okta-vue'
import BudgetHistorie from '@/components/BudgetHistorie.vue'

type BudgetResponse = {
  amount: number
}

const baseUrl = import.meta.env.VITE_APP_BACKEND_BASE_URL
const $auth = useAuth()
const email = ref('')   // E-Mail des eingeloggten Nutzers, wird in onMounted gefüllt

const budget = ref(0)                       // aktuell gespeichertes Budget
const input = ref('')                       // Text im Eingabefeld
const error = ref('')                       // Fehlermeldung für den User

// Budget vom Backend holen.
function requestBudget(): void {
  axios
    .get<BudgetResponse>(`${baseUrl}/api/budget?owner=${email.value}`)
    .then((response) => (budget.value = response.data.amount))
    .catch((e) => {
      error.value = 'Budget konnte nicht geladen werden. Läuft das Backend?'
      console.log(e)
    })
}

// Neues Budget an das Backend schicken
function saveBudget(): void {
  error.value = ''

  // Komma als Dezimaltrenner erlauben ("12,50" -> 12.5)
  const amount = Number(input.value.replace(',', '.'))

  if (input.value.trim() === '' || isNaN(amount) || amount < 0) {
    error.value = 'Bitte einen gültigen Betrag eingeben.'
    return
  }

  axios
    .put<BudgetResponse>(`${baseUrl}/api/budget`, { amount: amount, owner: email.value })
    .then((response) => {
      budget.value = response.data.amount
      input.value = ''
    })
    .catch((e) => {
      error.value = 'Budget konnte nicht gespeichert werden.'
      console.log(e)
    })
}

// Erst die E-Mail von Okta holen, dann Budget laden (wie im DynamicForm.vue vom Prof)
// Die Historie lädt sich jetzt selbst in BudgetHistorie.vue
onMounted(async () => {
  const user = await $auth.getUser()   // warten, bis Okta den Nutzer liefert
  if (user.email) {                    // nur wenn es eine E-Mail gibt
    email.value = user.email
  }
  requestBudget()
})
</script>

<template>
  <!-- page = schwarze Box wie bei der Vorratsliste, data-bs-theme="dark" = Bootstrap dunkel -->
  <div class="page" data-bs-theme="dark">
    <div class="container py-4">

      <h1>Dashboard</h1>

      <!-- row = Zeile mit Spalten, g-12 = großer Abstand zwischen den Spalten, mt-9 = Abstand nach oben -->
      <div class="row g-12 mt-9">

        <!-- linke Spalte: Budget. md:col-6 = ab Tablet halbe Breite -->
        <div class="md:col-6">
          <!-- fs-2xl = etwas größere Überschrift, mb-5 = Abstand nach unten -->
          <h2 class="fs-2xl mb-5">Budget</h2>

          <!-- fs-3xl = große Zahl, px-12 = breiter, py-3 = Innenabstand oben/unten, rounded-7 = gleiche Rundung wie die Karten -->
          <div class="d-inline-block border rounded-7 px-12 py-3 fs-3xl fw-semibold">
            {{ budget.toFixed(2) }} €
          </div>

          <!-- gap-5 = Abstand zwischen Feld und Button, mt-9 = Abstand nach oben -->
          <div class="d-flex justify-content-start gap-5 mt-9">
            <input
              v-model="input"
              class="form-control form-control-lg w-auto"
              size="15"
              type="text"
              inputmode="decimal"
              placeholder="Neues Budget"
              @keyup.enter="saveBudget"
            />
            <button class="btn btn-solid theme-success btn-lg" @click="saveBudget">Speichern</button>
          </div>
          <p v-if="error" class="fg-danger mt-2">{{ error }}</p>
        </div>

        <!-- rechte Spalte: Historie, steckt in components/BudgetHistorie.vue -->
        <div class="md:col-6">
          <BudgetHistorie />
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
/* schwarze Box wie in StockList.vue */
.page {
  background-color: #181818;
  color: #ffffff;
  min-height: 100vh;
  box-sizing: border-box;
}
</style>
