import { describe, it, expect } from 'vitest'
import { shallowMount } from '@vue/test-utils'
import HelloWorld from '@/components/HelloWorld.vue'

describe('HelloWorld', () => {
  it('zeigt den Titel an, der als Prop übergeben wird', () => {
    const wrapper = shallowMount(HelloWorld, { props: { msg: 'EVF-Studylife' } })
    expect(wrapper.text()).toContain('EVF-Studylife')
  })
})
