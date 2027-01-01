<script setup lang="ts">
// =====================================================
// To-Dos
// =====================================================
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useAuth } from '@okta/okta-vue'


type Todo = {
  id: number
  text: string
  erledigt: boolean
}

const baseUrl = import.meta.env.VITE_APP_BACKEND_BASE_URL
const $auth = useAuth()
const email = ref('')   // E-Mail des eingeloggten Nutzers, wird in onMounted gefüllt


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

// Erst die E-Mail von Okta holen, dann To-Dos laden (wie im DynamicForm.vue vom Prof)
onMounted(async () => {
  const user = await $auth.getUser()   // warten, bis Okta den Nutzer liefert
  if (user.email) {                    // nur wenn es eine E-Mail gibt
    email.value = user.email
  }
  requestTodos()
})
</script>

<template>
  <!-- To-Do-Liste, flex-grow-1 = nimmt den restlichen Platz neben dem Timer -->
  <div class="flex-grow-1">
    <h1>To-Dos</h1>

    <div class="d-flex gap-2 mb-3">
      <input v-model="neuesTodo" maxlength="255" class="form-control" placeholder="Neue Aufgabe" @keyup.enter="addTodo()" />
      <button class="btn btn-solid theme-success" @click="addTodo()">Hinzufügen</button>
    </div>

    <!-- list-group = Liste mit Linien zwischen den Einträgen -->
    <ul class="list-group">
      <li v-for="t in todos" :key="t.id" class="list-group-item d-flex align-items-center gap-3">
        <!-- runder Haken zum Abhaken -->
        <input type="checkbox" class="check rounded-circle mt-0" :checked="t.erledigt" @click="abhaken(t.id)" />
        <!-- erledigte Einträge durchgestrichen und blasser -->
        <span class="flex-grow-1" :class="{ 'text-decoration-line-through opacity-50': t.erledigt }">{{ t.text }}</span>
        <!-- btn-close = kleines X zum Löschen -->
        <button class="btn-close" @click="todoLoeschen(t.id)"></button>
      </li>
    </ul>
  </div>
</template>
