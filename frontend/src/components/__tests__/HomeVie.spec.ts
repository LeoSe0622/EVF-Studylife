import { describe, it, expect } from 'vitest'
import { shallowMount } from '@vue/test-utils'
import HomeView from '@/views/HomeView.vue'

describe('HomeView', () => {
  it('zeigt die Begrüßung an', () => {
    const wrapper = shallowMount(HomeView)
    expect(wrapper.text()).toContain('Willkommen bei EVF-Studylife')
  })
})
