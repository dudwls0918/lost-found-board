<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const mode = ref('login')
const form = ref({
  username: '',
  password: '',
  nickname: '',
})
const loading = ref(false)
const error = ref('')

async function submit() {
  loading.value = true
  error.value = ''

  try {
    if (mode.value === 'login') {
      await authStore.login({
        username: form.value.username,
        password: form.value.password,
      })
    } else {
      await authStore.register(form.value)
    }
    await router.push(route.query.redirect || '/')
  } catch (exception) {
    error.value = exception.response?.data?.message || '처리 중 오류가 발생했습니다.'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="panel narrow">
    <div class="tabs">
      <button :class="{ active: mode === 'login' }" type="button" @click="mode = 'login'">로그인</button>
      <button :class="{ active: mode === 'register' }" type="button" @click="mode = 'register'">회원가입</button>
    </div>

    <form class="form" @submit.prevent="submit">
      <label>
        아이디
        <input v-model="form.username" required autocomplete="username" />
      </label>
      <label>
        비밀번호
        <input v-model="form.password" required type="password" minlength="4" autocomplete="current-password" />
      </label>
      <label v-if="mode === 'register'">
        닉네임
        <input v-model="form.nickname" required autocomplete="nickname" />
      </label>
      <p v-if="error" class="error">{{ error }}</p>
      <button class="primary" :disabled="loading" type="submit">
        {{ loading ? '처리 중...' : mode === 'login' ? '로그인' : '회원가입' }}
      </button>
    </form>
  </section>
</template>
