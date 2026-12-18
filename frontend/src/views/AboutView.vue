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

  if (input.value.trim() === '' || !Number.isFinite(amount) || amount < 0) {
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
  const userClaims = await $auth.getUser()
  email.value = userClaims.email ? userClaims.email.toString() : ''
  requestBudget()
})
</script>

<template>
  <!-- container-fluid = volle Breite, beginnt links -->
  <div class="container-fluid py-4">

    <h1 class="mb-5">Dashboard</h1>

    <!-- row = Zeile, g-5 = großer Abstand zwischen den Spalten -->
    <div class="row g-5">

      <!-- linke Spalte: Budget anlegen. col-md-6 = halbe Breite ab Tablet -->
      <div class="col-md-6">
        <div class="fs-2 mb-3">Budget</div>

        <!-- display-4 = sehr große Zahl, px-4 py-2 = Innenabstand -->
        <div class="d-inline-block border rounded-3 px-4 py-2 display-4 fw-semibold">
          {{ budget.toFixed(2) }}
        </div>

        <!-- gap-3 = Abstand zwischen Feld und Button, mt-4 = Abstand nach oben -->
        <div class="d-flex gap-3 mt-4">
          <input
            v-model="input"
            class="form-control form-control-lg w-auto"
            size="15"
            type="text"
            inputmode="decimal"
            placeholder="Neues Budget"
            @keyup.enter="saveBudget"
          />
          <button class="btn btn-success btn-lg" @click="saveBudget">Speichern</button>
        </div>

        <p v-if="error" class="text-danger mt-3">{{ error }}</p>
      </div>

      <!-- rechte Spalte: Historie (steckt in components/BudgetHistorie.vue) -->
      <div class="col-md-6">
        <BudgetHistorie />
      </div>

    </div>
  </div>
</template>
