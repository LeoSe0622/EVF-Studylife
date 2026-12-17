<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import axios from 'axios'
import { useAuth } from '@okta/okta-vue'

type Todo = {
  id: number
  text: string
  erledigt: boolean
}

type Timer = {
  id: number
  minuten: number
}

const baseUrl = import.meta.env.VITE_APP_BACKEND_BASE_URL
const $auth = useAuth()
const email = ref('')   // E-Mail des eingeloggten Nutzers, wird in onMounted gefüllt

// =====================================================
// To-Dos
// =====================================================
const todos = ref<Todo[]>([])
const neuesTodo = ref('')

// alle To-Dos vom Backend holen
function requestTodos(): void {
  axios
    .get<Todo[]>(`${baseUrl}/fokus/todos?owner=${email.value}`)
    .then((response) => (todos.value = response.data))
    .catch((error) => console.log(error))
}

// neues To-Do speichern und danach die Liste neu laden
function addTodo(): void {
  if (neuesTodo.value.trim() === '') return
  axios
    .post(`${baseUrl}/fokus/todos`, { text: neuesTodo.value, owner: email.value })
    .then(() => {
      neuesTodo.value = ''
      requestTodos()
    })
    .catch((error) => console.log(error))
}

// To-Do abhaken und danach die Liste neu laden
function abhaken(id: number): void {
  axios
    .put(`${baseUrl}/fokus/todos/${id}/abhaken`)
    .then(() => requestTodos())
    .catch((error) => console.log(error))
}

// To-Do löschen und danach die Liste neu laden
function todoLoeschen(id: number): void {
  axios
    .delete(`${baseUrl}/fokus/todos/${id}`)
    .then(() => requestTodos())
    .catch((error) => console.log(error))
}

// =====================================================
// Timer (Dauer einstellbar)
// =====================================================
const startSekunden = ref(25 * 60) // jetzt ref, damit änderbar
const seconds = ref(startSekunden.value)
const running = ref(false)
let interval: number | undefined

// macht aus z. B. 1500 Sekunden die Anzeige "25:00"
const display = computed(() => {
  const m = String(Math.floor(seconds.value / 60)).padStart(2, '0')
  const s = String(seconds.value % 60).padStart(2, '0')
  return `${m}:${s}`
})

// Start / Pause
function toggle(): void {
  if (running.value) {
    clearInterval(interval)
    running.value = false
  } else {
    running.value = true
    // jede Sekunde eins runterzählen, bei 0 anhalten
    interval = setInterval(() => {
      if (seconds.value > 0) {
        seconds.value--
      } else {
        clearInterval(interval)
        running.value = false
      }
    }, 1000)
  }
}

// Timer anhalten und wieder auf die gewählte Dauer setzen
function reset(): void {
  clearInterval(interval)
  running.value = false
  seconds.value = startSekunden.value
}

// =====================================================
// Gespeicherte Timer (Backend)
// =====================================================
const timerListe = ref<Timer[]>([])
const neueMinuten = ref<number | null>(null)

// alle Timer vom Backend holen
function requestTimer(): void {
  axios
    .get<Timer[]>(`${baseUrl}/fokus/timer?owner=${email.value}`)
    .then((response) => (timerListe.value = response.data))
    .catch((error) => console.log(error))
}

// Timer auswählen -> Dauer übernehmen und zurücksetzen
function timerWaehlen(t: Timer): void {
  if (running.value) return
  startSekunden.value = t.minuten * 60
  reset()
}

// neuen Timer speichern und Liste neu laden
function timerHinzufuegen(): void {
  if (!neueMinuten.value || neueMinuten.value <= 0) return
  axios
    .post(`${baseUrl}/fokus/timer`, { minuten: neueMinuten.value, owner: email.value })
    .then(() => {
      neueMinuten.value = null
      requestTimer()
    })
    .catch((error) => console.log(error))
}

// Timer löschen und Liste neu laden
function timerLoeschen(id: number): void {
  axios
    .delete(`${baseUrl}/fokus/timer/${id}`)
    .then(() => requestTimer())
    .catch((error) => console.log(error))
}

// Erst die E-Mail von Okta holen, dann To-Dos und Timer laden (wie im DynamicForm.vue vom Prof)
onMounted(async () => {
  const userClaims = await $auth.getUser()
  email.value = userClaims.email ? userClaims.email.toString() : ''
  requestTodos()
  requestTimer()
})

// beim Verlassen der Seite den Timer stoppen
onUnmounted(() => clearInterval(interval))
</script>

<template>
  <!-- d-md-flex = ab Tablet-Breite nebeneinander, gap-5 = Abstand dazwischen -->
  <div class="container py-4 d-md-flex gap-5">

    <!-- linke Seite: To-Do-Liste, flex-grow-1 = nimmt den restlichen Platz -->
    <div class="flex-grow-1">
      <h1>To-Dos</h1>

      <div class="d-flex gap-2 mb-3">
        <input v-model="neuesTodo" class="form-control" placeholder="Neue Aufgabe" @keyup.enter="addTodo()" />
        <button class="btn btn-success" @click="addTodo()">Hinzufügen</button>
      </div>

      <!-- list-group = Liste mit Linien zwischen den Einträgen -->
      <ul class="list-group">
        <li v-for="t in todos" :key="t.id" class="list-group-item d-flex align-items-center gap-3">
          <!-- runder Haken zum Abhaken -->
          <input type="checkbox" class="form-check-input rounded-circle mt-0" :checked="t.erledigt" @click="abhaken(t.id)" />
          <!-- erledigte Einträge durchgestrichen und blasser -->
          <span class="flex-grow-1" :class="{ 'text-decoration-line-through opacity-50': t.erledigt }">{{ t.text }}</span>
          <!-- btn-close = kleines X zum Löschen -->
          <button class="btn-close" @click="todoLoeschen(t.id)"></button>
        </li>
      </ul>
    </div>

    <!-- rechte Seite: Timer -->
    <div class="d-flex flex-column align-items-center gap-3 mt-5">
      <!-- rounded-circle = Kreis -->
      <div class="rounded-circle border border-4 d-flex flex-column align-items-center justify-content-center" style="width: 220px; height: 220px">
        <span class="text-secondary">Timer</span>
        <span class="display-5 fw-bold">{{ display }}</span>
      </div>

      <div class="d-flex gap-2">
        <button class="btn btn-success" @click="toggle()">{{ running ? 'Pause' : 'Start' }}</button>
        <button class="btn btn-secondary" @click="reset()">Reset</button>
      </div>

      <!-- gespeicherte Timer zum Auswählen -->
      <div class="d-flex flex-wrap justify-content-center gap-2" style="max-width: 260px">
        <div v-for="t in timerListe" :key="t.id" class="btn-group btn-group-sm">
          <button
            class="btn"
            :class="startSekunden === t.minuten * 60 ? 'btn-success' : 'btn-outline-success'"
            :disabled="running"
            @click="timerWaehlen(t)"
          >
            {{ t.minuten }} Min
          </button>
          <button class="btn btn-outline-secondary" :disabled="running" @click="timerLoeschen(t.id)">×</button>
        </div>
      </div>

      <!-- neuen Timer anlegen -->
      <div class="d-flex gap-2" style="max-width: 260px">
        <input v-model.number="neueMinuten" type="number" min="1" class="form-control form-control-sm" placeholder="Minuten" style="width: 100px" @keyup.enter="timerHinzufuegen()" />
        <button class="btn btn-sm btn-success" @click="timerHinzufuegen()">+</button>
      </div>
    </div>

  </div>
</template>
