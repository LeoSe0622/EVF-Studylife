import { describe, it, expect, vi } from 'vitest'
import { shallowMount, flushPromises } from '@vue/test-utils'
import axios from 'axios'
import RezeptVorschlag from '@/components/RezeptVorschlag.vue'

//KI-Hinweis: Für das erstellen dieser Tests wurde verstärkt KI verwendet
// axios mocken wie beim Prof (DynamicForm.spec.ts)
vi.mock('axios')

// Abweichung von der Vorlesung: useAuth braucht ein getUser(), weil unser onMounted kein try/catch hat
vi.mock('@okta/okta-vue', () => ({
  useAuth: () => ({ getUser: () => Promise.resolve({ email: 'test@htw-berlin.de' }) })
}))

describe('RezeptVorschlag', () => {
  it('zeigt das Rezept vom Backend an', async () => {
    vi.mocked(axios, true).post.mockResolvedValueOnce({ data: { text: 'Nudeln mit Tomatensoße' } })
    const wrapper = shallowMount(RezeptVorschlag)
    await flushPromises()

    await wrapper.find('button').trigger('click')   // Nutzer klickt "Rezept vorschlagen"
    await flushPromises()

    expect(wrapper.text()).toContain('Nudeln mit Tomatensoße')
  })

  it('zeigt eine Fehlermeldung, wenn das Backend nicht erreichbar ist', async () => {
    vi.mocked(axios, true).post.mockRejectedValueOnce(new Error('Network Error'))   // Backend antwortet nicht
    const wrapper = shallowMount(RezeptVorschlag)
    await flushPromises()

    await wrapper.find('button').trigger('click')
    await flushPromises()

    expect(wrapper.text()).toContain('Das Backend ist nicht erreichbar.')
  })
})
