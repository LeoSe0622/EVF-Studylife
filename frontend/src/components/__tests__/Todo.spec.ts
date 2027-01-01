import { describe, it, expect, vi } from 'vitest'
import { shallowMount, flushPromises } from '@vue/test-utils'
import axios from 'axios'
import Todo from '@/components/Todo.vue'


//KI-Hinweis: Für das erstellen dieser Tests wurde verstärkt KI verwendet
// axios mocken wie beim Prof (DynamicForm.spec.ts)
vi.mock('axios')

// Abweichung von der Vorlesung: useAuth braucht ein getUser(), weil unser onMounted kein try/catch hat
vi.mock('@okta/okta-vue', () => ({
  useAuth: () => ({ getUser: () => Promise.resolve({ email: 'test@htw-berlin.de' }) })
}))

describe('Todo', () => {
  it('zeigt die To-Dos vom Backend an', async () => {
    vi.mocked(axios, true).get.mockResolvedValueOnce({
      data: [
        { id: 1, text: 'Lernen', erledigt: false },
        { id: 2, text: 'Sport', erledigt: true }
      ]
    })
    const wrapper = shallowMount(Todo)
    await flushPromises()

    expect(wrapper.text()).toContain('Lernen')
    expect(wrapper.text()).toContain('Sport')
  })

  it('schickt ein neues To-Do ans Backend', async () => {
    vi.mocked(axios, true).get.mockResolvedValue({ data: [] })   // Liste laden (am Anfang und nach dem Speichern)
    vi.mocked(axios, true).post.mockResolvedValue({})            // To-Do speichern
    const wrapper = shallowMount(Todo)
    await flushPromises()

    await wrapper.find('input').setValue('Milch kaufen')   // Nutzer tippt
    await wrapper.find('button').trigger('click')          // Nutzer klickt "Hinzufügen"
    await flushPromises()

    // post wurde mit dem Text und der E-Mail aus dem Okta-Mock aufgerufen
    expect(axios.post).toHaveBeenCalledWith(expect.anything(), {
      text: 'Milch kaufen',
      owner: 'test@htw-berlin.de'
    })
  })
})
