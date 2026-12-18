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
  <div class="container py-4">

    <h1>Dashboard</h1>

    <!-- text-start = linksbündig -->
    <div class="text-start mt-5">
      <!-- fs-2 = größere Überschrift für "Budget" -->
      <div class="fs-2">Budget</div>
      <!-- display-5 = sehr große Zahl, fw-semibold = halbfett, px-3 py-1 = Innenabstand -->
      <div class="d-inline-block border rounded-3 px-3 py-1 display-5 fw-semibold">
        {{ budget.toFixed(2) }}
      </div>
    </div>

    <!-- justify-content-start = Feld und Button links -->
    <div class="d-flex justify-content-start gap-2 mt-3">
      <!-- form-control-lg / btn-lg = passend zur größeren Anzeige -->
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

    <p v-if="error" class="text-danger text-start mt-2">{{ error }}</p>

    <!-- Historie der Abzüge, steckt jetzt in components/BudgetHistorie.vue -->
    <BudgetHistorie />

  </div>
</template>
