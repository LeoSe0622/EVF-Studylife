<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useAuth } from '@okta/okta-vue'

type Eintrag = {
  id: number
  menge: number
  artikel: { name: string }
}

const items = ref<Eintrag[]>([])
const baseUrl = import.meta.env.VITE_APP_BACKEND_BASE_URL
const $auth = useAuth()
const email = ref('')   // E-Mail des eingeloggten Nutzers, wird in onMounted gefüllt

const neuerArtikel = ref('')
const menge = ref(1)
const error = ref('')         // Fehlermeldung beim Hinzufügen
const kostenError = ref('')   // Fehlermeldung bei den Kosten

//ref damit sich ändern kann, Array zum speichern der abgehackten ids
const gekauft = ref<number[]>([])   // IDs der abgehakten Einträge

const zeigeKosten = ref(false)   // Kosten-Eingabe sichtbar?
const kosten = ref(0)            // eingegebener Betrag

//liste für favoriten
const favoriten = ref<Eintrag[]>([])


function requestArtikel(): void {
  axios
    .get<Eintrag[]>(`${baseUrl}/einkaufsliste?owner=${email.value}`)
    .then((response) => (items.value = response.data))
    .catch((error) => console.log(error))
}

function addArtikel(): void{

  error.value = ''   // alte Meldung entfernen

  // ohne Namen nichts speichern
  if (neuerArtikel.value.trim() === '') {
    error.value = 'Bitte einen gültigen Namen eingeben.'
    return
  }
  // Menge muss mindestens 1 sein
  if (menge.value < 1) {
    error.value = 'Bitte einen gültigen Betrag eingeben.'
    return
  }

  axios
    .post(`${baseUrl}/einkaufsliste`,  { name: neuerArtikel.value, menge: menge.value, owner: email.value })
    .then((respone) => {items.value.push(respone.data)
      neuerArtikel.value= ''})
    .catch((error) => console.log(error))
}

function einkaufAbschließen(): void{
  axios
    .put(`${baseUrl}/einkaufsliste/abschliessen`, gekauft.value)
    .then(() => {
      // gekauft const leeren
      gekauft.value = []
      //aktikel neu ausgeben da ja jetzt abgeschlossen
      requestArtikel()
      zeigeKosten.value = true   // jetzt nach den Kosten fragen
    })
    .catch((error) => console.log(error))
}

function kostenAbziehen(): void {
  kostenError.value = ''   // alte Meldung entfernen
  // Betrag muss größer als 0 sein, sonst lehnt das Backend ihn ab
  if (kosten.value <= 0) {
    kostenError.value ="Kosten müssen größer null sein!"
    return
  }
  axios
    .put(`${baseUrl}/api/budget/ausgabe`, { amount: kosten.value, owner: email.value })
    .then(() => {
      kosten.value = 0
      zeigeKosten.value = false   // Eingabe wieder ausblenden
    })
    .catch((error) => console.log(error))
}


// Favoriten vom Backend holen
function requestFavoriten(): void {
  axios
    .get<Eintrag[]>(`${baseUrl}/favoriten?owner=${email.value}`)
    .then((response) => (favoriten.value = response.data))
    .catch((error) => console.log(error))
}

// Artikel als Favorit speichern
function alsFavorit(name: string, menge: number): void {
  axios
    .post(`${baseUrl}/favoriten`, { name: name, menge: menge, owner:email.value })
    .then(() => requestFavoriten())
    .catch((error) => console.log(error))
}

// Favorit auf die Einkaufsliste setzen
function favoritEinfuegen(name: string, menge: number): void {
  axios
    .post(`${baseUrl}/einkaufsliste`, { name: name, menge: menge, owner: email.value })
    .then(() => requestArtikel())
    .catch((error) => console.log(error))
}

// Favorit löschen
function favoritLoeschen(id: number): void {
  axios
    .delete(`${baseUrl}/eintrag/${id}`)
    .then(() => requestFavoriten())
    .catch((error) => console.log(error))
}

// Eintrag löschen und danach die Liste neu laden
function eintragLoeschen(id: number): void {
  gekauft.value = []   // Haken zurücksetzen, damit kein gelöschter Eintrag abgehakt bleibt
  axios
    .delete(`${baseUrl}/eintrag/${id}`)
    .then(() => requestArtikel())
    .catch((error) => console.log(error))
}

// Liste automatisch laden, sobald die Komponente angezeigt wird
onMounted(async () => {
  const user = await $auth.getUser()   // warten, bis Okta den Nutzer liefert
  if (user.email) {                    // nur wenn es eine E-Mail gibt
    email.value = user.email
  }
  requestArtikel()
  requestFavoriten()
})

</script>

<template>
  <div class="container py-4">

    <!-- NEU: große Überschrift wie bei Dashboard, To-Dos und Vorratsliste -->
    <h1>Einkaufsliste</h1>

    <!-- NEU: mt-9 = Abstand nach oben (wie im Dashboard). row = Zeile mit Spalten, g-12 = großer Abstand dazwischen -->
    <div class="row g-12 mt-9">

      <!-- linke Spalte: Einkaufsliste. md:col-6 = ab Tablet halbe Breite -->
      <div class="md:col-6">
        <!-- card = Kasten mit Rahmen -->
        <div class="card">
          <div class="card-body">

            <!-- input-group = Felder und Button in einer Zeile -->
            <div class="input-group mb-3">
              <input v-model="neuerArtikel" maxlength="255" class="form-control" placeholder="Artikelname" />
              <input v-model.number="menge" type="number" class="form-control" style="max-width: 80px" />
              <button class="btn btn-solid theme-success" @click="addArtikel()">Hinzufügen</button>
            </div>
            <!-- fg-danger = rote Schrift -->
            <p v-if="error" class="fg-danger">{{ error }}</p>

            <!-- list-group = Liste mit Linien zwischen den Einträgen -->
            <ul class="list-group mb-3">
              <li v-for="e in items" :key="e.id" class="list-group-item d-flex align-items-center gap-2">
                <input type="checkbox" :value="e.id" v-model="gekauft" class="check mt-0" /> <!-- in die const binden-->
                <span>{{ e.menge }}× {{ e.artikel.name }}</span> <!-- span um zu sagen was durchgestrichen werden soll-->
                <button class="btn btn-sm btn-solid theme-warning" @click="alsFavorit(e.artikel.name, e.menge)">★</button>
                <button class="btn btn-sm btn-outline theme-danger" @click="eintragLoeschen(e.id)">×</button>
              </li>
            </ul>

            <!-- um einkauf abzuschließen-->
            <!-- w-100 = Button über die ganze Breite -->
            <button class="btn btn-solid theme-success w-100" @click="einkaufAbschließen()">Einkauf abschließen</button>

            <!-- erscheint erst nach dem Abschließen -->
            <div v-if="zeigeKosten" class="mt-4">
              <p class="mb-2">Was hat der Einkauf gekostet?</p>
              <div class="input-group">
                <input v-model.number="kosten" type="number" class="form-control" />
                <button class="btn btn-solid theme-success" @click="kostenAbziehen()">Abziehen</button>
              </div>
              <p v-if="kostenError" class="fg-danger mt-2">{{ kostenError }}</p>
            </div>

          </div>
        </div>
      </div>

      <!-- rechte Spalte: Favoriten. Klick auf den Kasten = Artikel kommt auf die Einkaufsliste -->
      <div class="md:col-6">
        <!-- NEU: fs-2xl = gleich groß wie "Budget" und "Historie", mb-5 = Abstand nach unten -->
        <h2 class="fs-2xl mb-5">Favoriten</h2>
        <div class="mb-3">
          <span v-for="f in favoriten" :key="f.id" class="me-2">
            <button class="btn btn-outline theme-success" @click="favoritEinfuegen(f.artikel.name, f.menge)">
              {{ f.menge }}× {{ f.artikel.name }}
            </button>
            <button class="btn btn-sm btn-outline theme-danger" @click="favoritLoeschen(f.id)">×</button>
          </span>
        </div>
      </div>

    </div>
  </div>
</template>
<style>
/* für alle input elemente die in span stehen*/
input:checked + span {
  text-decoration: line-through;
  opacity: 0.5;
}
</style>
