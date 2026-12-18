import { describe, it, expect } from 'vitest'
import { shallowMount } from '@vue/test-utils'
import Fokus from '@/views/Fokus.vue'
import Todo from '@/components/Todo.vue'
import Timer from '@/components/Timer.vue'

describe('Fokus', () => {
  it('zeigt Todo und Timer an', () => {
    const wrapper = shallowMount(Fokus)
    expect(wrapper.findComponent(Todo).exists()).toBe(true)
    expect(wrapper.findComponent(Timer).exists()).toBe(true)
  })
})
