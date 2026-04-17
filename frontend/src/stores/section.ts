import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

type SectionType = 'student' | 'recruitment'

export const useSectionStore = defineStore('section', () => {
  const section = ref<SectionType>((localStorage.getItem('section') as SectionType) || 'student')

  const isStudentSection = computed(() => section.value === 'student')
  const isRecruitmentSection = computed(() => section.value === 'recruitment')

  const setSection = (s: SectionType) => {
    section.value = s
    localStorage.setItem('section', s)
  }

  return {
    section,
    isStudentSection,
    isRecruitmentSection,
    setSection,
  }
})
