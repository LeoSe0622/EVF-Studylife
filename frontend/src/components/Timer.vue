<script setup lang="ts">

import {useAuth} from "@okta/okta-vue";
import { ref, computed, onMounted, onUnmounted } from 'vue'
import axios from 'axios'


type Timer = {
  id: number
  minuten: number
}

const baseUrl = import.meta.env.VITE_APP_BACKEND_BASE_URL
const $auth = useAuth()
const email = ref('')   // E-Mail des eingeloggten Nutzers, wird in onMounted gefüllt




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
    interval = window.setInterval(() => {   // window. = Browser-Version, gibt eine number zurück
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
  const user = await $auth.getUser()
  if (user.email) {                    // nur wenn es eine E-Mail gibt
    email.value = user.email
  }
  requestTimer()
})

// beim Verlassen der Seite den Timer stoppen
onUnmounted(() => clearInterval(interval))
</script>

<template>
  <!-- Timer unter den To-Dos. mt-12 = 3rem Außenabstand, pt-12 = 3rem Innenabstand (zusammen 6rem) -->
  <div class="d-flex flex-column align-items-center gap-3 mt-12 pt-12">
    <!-- NEU: rounded-circle = Kreis, 260px damit die größere Zeit hineinpasst -->
    <div class="rounded-circle border border-4 d-flex flex-column align-items-center justify-content-center" style="width: 260px; height: 260px">
      <!-- NEU: fs-lg = "Timer" etwas größer -->
      <span class="fg-3 fs-lg">Timer</span>
      <!-- NEU: fs-5xl = sehr große Zeitanzeige -->
      <span class="fs-5xl fw-bold">{{ display }}</span>
    </div>

    <div class="d-flex gap-2">
      <button class="btn btn-solid theme-success" @click="toggle()">
        <span v-if="running">Pause</span>
        <span v-else>Start</span>
      </button>
      <button class="btn btn-solid theme-secondary" @click="reset()">Reset</button>
    </div>

    <!-- gespeicherte Timer zum Auswählen -->
    <div class="d-flex flex-wrap justify-content-center gap-2" style="max-width: 260px">
      <div v-for="t in timerListe" :key="t.id" class="btn-group btn-group-sm">
        <button
          class="btn theme-success"
          :class="startSekunden === t.minuten * 60 ? 'btn-solid' : 'btn-outline'"
          :disabled="running"
          @click="timerWaehlen(t)"
        >
          {{ t.minuten }} Min
        </button>
        <button class="btn btn-outline theme-secondary" :disabled="running" @click="timerLoeschen(t.id)">×</button>
      </div>
    </div>

    <!-- neuen Timer anlegen -->
    <div class="d-flex gap-2" style="max-width: 260px">
      <input v-model.number="neueMinuten" type="number" min="1" class="form-control form-control-sm" placeholder="Minuten" style="width: 100px" @keyup.enter="timerHinzufuegen()" />
      <button class="btn btn-sm btn-solid theme-success" @click="timerHinzufuegen()">+</button>
    </div>
  </div>
</template>
