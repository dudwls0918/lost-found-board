<script setup>
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
</script>

<template>
  <header class="site-header">
    <RouterLink class="brand" to="/">
      <span class="brand-mark">LF</span>
      <span>분실물 찾기</span>
    </RouterLink>
    <nav>
      <RouterLink to="/">게시판</RouterLink>
      <RouterLink v-if="authStore.isLoggedIn" to="/lost-items/new">등록하기</RouterLink>
      <RouterLink v-if="authStore.isLoggedIn" to="/mypage">마이페이지</RouterLink>
      <RouterLink v-if="!authStore.isLoggedIn" to="/login">로그인</RouterLink>
      <button v-else type="button" @click="authStore.logout()">로그아웃</button>
    </nav>
  </header>
</template>
