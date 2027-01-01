import { describe, it, expect, vi } from 'vitest'
import { shallowMount, flushPromises } from '@vue/test-utils'
import { nextTick } from 'vue'
import axios from 'axios'
import Timer from '@/components/Timer.vue'

//KI-Hinweis: Für das erstellen dieser Tests wurde verstärkt KI verwendet
// axios mocken wie beim Prof (DynamicForm.spec.ts)
vi.mock('axios')

// Abweichung von der Vorlesung: useAuth braucht ein getUser(), weil unser onMounted kein try/catch hat
vi.mock('@okta/okta-vue', () => ({
  useAuth: () => ({ getUser: () => Promise.resolve({ email: 'test@htw-berlin.de' }) })
}))

describe('Timer', () => {
  it('wechselt beim Klick auf Start zu Pause', async () => {
    vi.mocked(axios, true).get.mockResolvedValue({ data: [] })   // gespeicherte Timer laden
    const wrapper = shallowMount(Timer)
    await flushPromises()

    const startButton = wrapper.find('.theme-success')   // Start/Pause-Button (erster .btn-success)
    expect(startButton.text()).toBe('Start')

    await startButton.trigger('click')
    expect(startButton.text()).toBe('Pause')

    wrapper.unmount()   // Timer stoppen, damit setInterval nicht weiterläuft
  })

  it('setzt die Zeit mit Reset wieder auf 25:00', async () => {
    vi.mocked(axios, true).get.mockResolvedValue({ data: [] })
    const wrapper = shallowMount(Timer)
    await flushPromises()

    vi.useFakeTimers()   // ab jetzt steuern wir die Zeit selbst

    await wrapper.find('.theme-success').trigger('click')   // Start
    vi.advanceTimersByTime(3000)                          // 3 Sekunden vorspulen
    await nextTick()                                      // Vue die Anzeige neu zeichnen lassen
    expect(wrapper.text()).toContain('24:57')

    await wrapper.find('.theme-secondary').trigger('click')   // Reset
    expect(wrapper.text()).toContain('25:00')

    vi.useRealTimers()   // echte Zeit zurück für die anderen Tests
  })
})
