import { describe, it, expect, vi } from 'vitest'
import { shallowMount, flushPromises } from '@vue/test-utils'
import axios from 'axios'
import StockList from '@/views/StockList.vue'

//KI-Hinweis: Für das erstellen dieser Tests wurde verstärkt KI verwendet
// axios mocken wie beim Prof (DynamicForm.spec.ts)
vi.mock('axios')

// Abweichung von der Vorlesung: useAuth braucht ein getUser(), weil unser onMounted kein try/catch hat
vi.mock('@okta/okta-vue', () => ({
  useAuth: () => ({ getUser: () => Promise.resolve({ email: 'test@htw-berlin.de' }) })
}))

describe('StockList', () => {
  it('zeigt die Vorräte vom Backend an', async () => {
    vi.mocked(axios, true).get.mockResolvedValueOnce({
      data: [
        { id: 1, menge: 3, artikel: { name: 'Nudeln' } },
        { id: 2, menge: 1, artikel: { name: 'Reis' } }
      ]
    })
    const wrapper = shallowMount(StockList)
    await flushPromises()

    expect(wrapper.text()).toContain('Nudeln')
    expect(wrapper.text()).toContain('Reis')
  })

  it('löscht einen Eintrag über das Backend', async () => {
    vi.mocked(axios, true).get.mockResolvedValue({
      data: [{ id: 1, menge: 3, artikel: { name: 'Nudeln' } }]
    })
    vi.mocked(axios, true).delete.mockResolvedValue({})
    const wrapper = shallowMount(StockList)
    await flushPromises()

    await wrapper.find('.theme-danger').trigger('click')   // Nutzer klickt "Löschen"
    await flushPromises()

    // delete wurde mit der richtigen id in der URL aufgerufen
    expect(axios.delete).toHaveBeenCalledWith(expect.stringContaining('/eintrag/1'))
  })
})
