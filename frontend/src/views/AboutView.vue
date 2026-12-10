<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'

type BudgetResponse = {
  amount: number
}

const baseUrl = import.meta.env.VITE_APP_BACKEND_BASE_URL

const budget = ref(0)        // aktuell gespeichertes Budget
const input = ref('')        // Text im Eingabefeld
const error = ref('')        // Fehlermeldung für den User

// Budget vom Backend holen.
function requestBudget(): void {
  axios
    .get<BudgetResponse>(`${baseUrl}/api/budget`)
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
    .put<BudgetResponse>(`${baseUrl}/api/budget`, { amount })
    .then((response) => {
      budget.value = response.data.amount
      input.value = ''
    })
    .catch((e) => {
      error.value = 'Budget konnte nicht gespeichert werden.'
      console.log(e)
    })
}

// Beim Öffnen der Seite automatisch laden
onMounted(requestBudget)
</script>

<template>
  <div class="container py-4">

    <h1>Dashboard</h1>

    <!-- text-end = rechtsbündig, fs-1 = große Schrift -->
    <div class="text-end fs-1 mt-5">
      <div>Budget</div>
      <div class="d-inline-block border rounded-3 px-3">{{ budget.toFixed(2) }}</div>
    </div>

    <!-- justify-content-end = Feld und Button rechts -->
    <div class="d-flex justify-content-end gap-2 mt-3">
      <!-- size="15" = Feld ist etwa 15 Zeichen breit -->
      <input
        v-model="input"
        class="form-control w-auto"
        size="15"
        type="text"
        inputmode="decimal"
        placeholder="Neues Budget"
        @keyup.enter="saveBudget"
      />
      <button class="btn btn-success" @click="saveBudget">Speichern</button>
    </div>

    <p v-if="error" class="text-danger text-end mt-2">{{ error }}</p>

  </div>
</template>
