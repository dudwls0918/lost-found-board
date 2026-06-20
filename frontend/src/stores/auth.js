import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import api from '@/api/axios'

const TOKEN_KEY = 'lost-found-token'
const USER_KEY = 'lost-found-user'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY))
  const user = ref(JSON.parse(localStorage.getItem(USER_KEY) || 'null'))
  const isLoggedIn = computed(() => Boolean(token.value))

  async function login(payload) {
    const { data } = await api.post('/auth/login', payload)
    setAuth(data)
  }

  async function register(payload) {
    const { data } = await api.post('/auth/register', payload)
    setAuth(data)
  }

  function setAuth(data) {
    token.value = data.token
    user.value = {
      id: data.userId,
      username: data.username,
      nickname: data.nickname,
    }
    localStorage.setItem(TOKEN_KEY, token.value)
    localStorage.setItem(USER_KEY, JSON.stringify(user.value))
  }

  function logout() {
    token.value = null
    user.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  return { token, user, isLoggedIn, login, register, logout }
})
