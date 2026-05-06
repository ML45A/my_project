import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref('')
  const role = ref('')
  const username = ref('')
  const cinemaId = ref(null)
  
  const setToken = (newToken) => {
    token.value = newToken
  }
  
  const setRole = (newRole) => {
    role.value = newRole
  }

  const setUsername = (newUsername) => {
    username.value = newUsername
  }

  const setCinemaId = (newCinemaId) => {
    cinemaId.value = newCinemaId
  }
  
  const logout = () => {
    token.value = ''
    role.value = ''
    username.value = ''
    cinemaId.value = null
    localStorage.clear()
  }
  
  return {
    token,
    role,
    username,
    cinemaId,
    setToken,
    setRole,
    setUsername,
    setCinemaId,
    logout
  }
}, {
  persist: true
})
