import { describe, it, expect, vi } from 'vitest'
import { shallowMount,flushPromises } from '@vue/test-utils'
import GroßList from '@/views/GroßList.vue'
import Einkaufsliste from '@/components/Einkaufsliste.vue'
import axios from 'axios'
//KI-Hinweis: Für das erstellen dieser Tests wurde verstärkt KI verwendet
// axios mocken wie beim Prof (DynamicForm.spec.ts)
vi.mock('axios')

// Abweichung von der Vorlesung: useAuth braucht ein getUser(), weil unser onMounted kein try/catch hat
vi.mock('@okta/okta-vue', () => ({
  useAuth: () => ({ getUser: () => Promise.resolve({ email: 'test@htw-berlin.de' }) })
}))

describe('GroßListe', () => {
  it('zeigt Einkaufsliste an', () => {
    const wrapper = shallowMount(GroßList)
    expect(wrapper.findComponent(Einkaufsliste).exists()).toBe(true)
  })
})
describe('Einkaufsliste', () => {
  it('fügt einen Artikel hinzu und zeigt ihn an', async () => {
    vi.mocked(axios, true).get.mockResolvedValue({ data: [] })   // Liste und Favoriten laden (leer)
    vi.mocked(axios, true).post.mockResolvedValue({
      data: { id: 1, menge: 2, artikel: { name: 'Milch' } }       // Backend gibt den neuen Eintrag zurück
    })
    const wrapper = shallowMount(Einkaufsliste)
    await flushPromises()

    await wrapper.find('input').setValue('Milch')              // Nutzer tippt den Artikelnamen
    await wrapper.find('.theme-success').trigger('click')        // Nutzer klickt "Hinzufügen"
    await flushPromises()

    expect(axios.post).toHaveBeenCalled()
    expect(wrapper.text()).toContain('Milch')
  })

  it('zeigt nach "Einkauf abschließen" das Kostenfeld', async () => {
    vi.mocked(axios, true).get.mockResolvedValue({ data: [] })
    vi.mocked(axios, true).put.mockResolvedValue({})
    const wrapper = shallowMount(Einkaufsliste)
    await flushPromises()

    expect(wrapper.text()).not.toContain('Was hat der Einkauf gekostet?')   // vorher: noch nicht da

    await wrapper.find('.theme-success.w-100').trigger('click')        // Nutzer klickt "Einkauf abschließen"
    await flushPromises()

    expect(wrapper.text()).toContain('Was hat der Einkauf gekostet?')       // nachher: Kostenfeld sichtbar
  })
})
