<script setup lang="ts">
import { ref,onMounted } from 'vue';
import axios from "axios";
import {useAuth} from "@okta/okta-vue";

// Eingabe und Zustand für den Rezeptvorschlag
const wunsch = ref('')      // optionaler Wunsch aus dem Textfeld
const rezept = ref('')      // Antwort von Gemini
const fehler = ref('')      // Fehlermeldung, falls etwas schiefgeht
const laedt = ref(false)    // true, solange wir auf die Antwort warten

const $auth = useAuth()
const email = ref('')   // E-Mail des eingeloggten Nutzers, wird in onMounted gefüllt

const baseUrl = import.meta.env.VITE_APP_BACKEND_BASE_URL

function rezeptVorschlagen(): void {
  laedt.value = true
  rezept.value = ''
  fehler.value = ''

  axios
    .post<{ text: string }>(`${baseUrl}/api/rezeptvorschlag?owner=${email.value}`, { text: wunsch.value })
    .then((response) => (rezept.value = response.data.text))
    .catch((error) => {
      console.log(error)
      if (error.response) {
        // Backend hat geantwortet
        fehler.value = error.response.data.text
      } else {
        // gar keine Antwort bekommen
        fehler.value = 'Das Backend ist nicht erreichbar.'
      }
    })
    .finally(() => (laedt.value = false))
}

// E-Mail von Okta holen, damit der Rezeptvorschlag zum richtigen Nutzer gehört
onMounted(async () => {
  const user = await $auth.getUser()   // warten, bis Okta den Nutzer liefert
  if (user.email) {                    // nur wenn es eine E-Mail gibt
    email.value = user.email
  }
})
</script>

<template>
  <div class="rezept-bereich">
    <h2>Rezeptvorschlag</h2>

    <!-- form-control = Bootstrap-Eingabefeld -->
    <input
      class="form-control"
      v-model="wunsch"
      type="text"
      maxlength="200"
      placeholder="Wunsch (optional), z. B. vegetarisch, unter 30 Minuten"
    />

    <button class="btn btn-solid theme-success" @click="rezeptVorschlagen()">
      <span v-if="laedt">Rezept wird erstellt…</span>
      <span v-else>Rezept vorschlagen</span>
    </button>

    <p v-if="fehler" class="fehler">{{ fehler }}</p>
    <div v-if="rezept" class="rezept-text">{{ rezept }}</div>
  </div>
</template>

<style scoped>
.rezept-bereich {
  margin-top: 40px;
}
.rezept-bereich input {
  width: 100%;
  max-width: 500px;
  padding: 8px;
  margin: 10px 10px 10px 0;
  box-sizing: border-box;
}
.fehler {
  color: #ff6b6b;
}
.rezept-text {
  margin-top: 20px;
  padding: 15px;
  border: 1px solid #555555;
  border-radius: 6px;
  white-space: pre-wrap; /* Zeilenumbrüche aus der Gemini-Antwort behalten */
  max-width: 700px;
}
</style>
