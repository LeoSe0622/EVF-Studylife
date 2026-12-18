import { describe, it, expect, vi } from 'vitest'
import { shallowMount } from '@vue/test-utils'
import BudgetHistorie from "@/components/BudgetHistorie.vue";
import {  flushPromises } from '@vue/test-utils'
import axios from 'axios'
import AboutView from "@/views/AboutView.vue";



// Erst Bugethistorie dann Aboutview selbst



// axios mocken wie beim Prof (DynamicForm.spec.ts)
vi.mock('axios')

// Abweichung von der Vorlesung: useAuth braucht ein getUser(), weil unser onMounted kein try/catch hat
vi.mock('@okta/okta-vue', () => ({
  useAuth: () => ({ getUser: () => Promise.resolve({ email: 'test@htw-berlin.de' }) })
}))


  describe('BudgetHistorie', () => {
    it('zeigt die Abzüge vom Backend an', async () => {
      vi.mocked(axios, true).get.mockResolvedValueOnce({
        data: [{ id: 1, betrag: 12.5, restBudget: 87.5, datum: '2026-12-17T17:45:00' }]
      })
      const wrapper = shallowMount(BudgetHistorie)
      await flushPromises()
      expect(wrapper.text()).toContain('12.50 €')
    })

    it('zeigt eine Meldung, wenn keine Abzüge da sind', async () => {
      vi.mocked(axios, true).get.mockResolvedValueOnce({ data: [] })
      const wrapper = shallowMount(BudgetHistorie)
      await flushPromises()
      expect(wrapper.text()).toContain('Noch keine Abzüge.')
    })
  })

describe('Dashboard (AboutView)', () => {
  it('schickt ein gültiges Budget ans Backend', async () => {
    vi.mocked(axios, true).get.mockResolvedValue({ data: { amount: 100 } })  // Budget laden
    vi.mocked(axios, true).put.mockResolvedValue({ data: { amount: 50 } })   // Budget speichern
    const wrapper = shallowMount(AboutView)
    //„Warte, bis alle offenen Promises abgearbeitet sind.“ Danach sind getUser, get und .then durch, und die Seite zeigt die Daten.
    await flushPromises()

    await wrapper.find('input').setValue('50')          // Nutzer tippt 50
    await wrapper.find('button').trigger('click')       // Nutzer klickt "Speichern"
    await flushPromises()

    expect(axios.put).toHaveBeenCalled()
    expect(wrapper.text()).toContain('50.00')
  })
  it('zeigt eine Fehlermeldung bei ungültiger Eingabe', async () => {
    vi.mocked(axios, true).get.mockResolvedValue({ data: { amount: 100 } })
    vi.mocked(axios, true).put.mockClear()               // Aufrufe aus Test 1 vergessen, also aus der liste löschen damit test nicht alte testdaten ausfruft
    const wrapper = shallowMount(AboutView)
    //„Warte, bis alle offenen Promises abgearbeitet sind.“ Danach sind getUser, get und .then durch, und die Seite zeigt die Daten.
    await flushPromises()

    await wrapper.find('input').setValue('abc')
    await wrapper.find('button').trigger('click')

    expect(wrapper.text()).toContain('Bitte einen gültigen Betrag eingeben.')
    expect(axios.put).not.toHaveBeenCalled()
  })
})
