<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '@/api/axios'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const item = ref(null)
const comments = ref([])
const commentContent = ref('')
const loading = ref(false)
const commentLoading = ref(false)
const error = ref('')
const commentError = ref('')

const isOwner = computed(() => {
  return authStore.user?.id && item.value?.authorId === authStore.user.id
})

function statusLabel(status) {
  return {
    LOST: '분실',
    FOUND: '습득',
    RESOLVED: '완료',
  }[status] || status
}

async function fetchItem() {
  loading.value = true
  error.value = ''

  try {
    const { data } = await api.get(`/lost-items/${route.params.id}`)
    item.value = data
  } catch (exception) {
    error.value = exception.response?.data?.message || '분실물 게시글을 불러오지 못했습니다.'
  } finally {
    loading.value = false
  }
}

async function fetchComments() {
  commentError.value = ''

  try {
    const { data } = await api.get(`/lost-items/${route.params.id}/comments`)
    comments.value = data
  } catch (exception) {
    commentError.value = exception.response?.data?.message || '댓글을 불러오지 못했습니다.'
  }
}

async function submitComment() {
  if (!commentContent.value.trim()) return

  commentLoading.value = true
  commentError.value = ''

  try {
    const { data } = await api.post(`/lost-items/${route.params.id}/comments`, {
      content: commentContent.value,
    })
    comments.value.push(data)
    commentContent.value = ''
  } catch (exception) {
    commentError.value = exception.response?.data?.message || '댓글을 저장하지 못했습니다.'
  } finally {
    commentLoading.value = false
  }
}

async function deleteComment(commentId) {
  if (!confirm('댓글을 삭제할까요?')) return

  try {
    await api.delete(`/lost-items/${route.params.id}/comments/${commentId}`)
    comments.value = comments.value.filter((comment) => comment.id !== commentId)
  } catch (exception) {
    commentError.value = exception.response?.data?.message || '댓글을 삭제하지 못했습니다.'
  }
}

async function deleteItem() {
  if (!confirm('이 게시글을 삭제할까요?')) return

  try {
    await api.delete(`/lost-items/${route.params.id}`)
    await router.push('/')
  } catch (exception) {
    error.value = exception.response?.data?.message || '분실물 게시글을 삭제하지 못했습니다.'
  }
}

onMounted(async () => {
  await fetchItem()
  await fetchComments()
})
</script>

<template>
  <p v-if="loading" class="notice">불러오는 중...</p>
  <p v-else-if="error" class="error">{{ error }}</p>

  <article v-else-if="item" class="detail">
    <div class="detail-head">
      <div>
        <span class="status" :class="item.status.toLowerCase()">{{ statusLabel(item.status) }}</span>
        <h1>{{ item.title }}</h1>
        <p>{{ item.category }} · {{ item.authorNickname }}</p>
      </div>
      <div v-if="isOwner" class="actions">
        <RouterLink class="secondary link-button" :to="`/lost-items/${item.id}/edit`">수정</RouterLink>
        <button class="danger" type="button" @click="deleteItem">삭제</button>
      </div>
    </div>

    <dl class="detail-grid">
      <div>
        <dt>장소</dt>
        <dd>{{ item.place }}</dd>
      </div>
      <div>
        <dt>분실/습득 날짜</dt>
        <dd>{{ item.eventDate }}</dd>
      </div>
      <div>
        <dt>연락처</dt>
        <dd>{{ item.contact }}</dd>
      </div>
    </dl>

    <section v-if="item.imageUrl" class="detail-image">
      <img :src="item.imageUrl" alt="게시글 첨부 사진" />
    </section>

    <section class="description">
      <h2>상세 설명</h2>
      <p>{{ item.description }}</p>
    </section>

    <section class="comments">
      <div class="comments-head">
        <h2>댓글</h2>
        <span>{{ comments.length }}개</span>
      </div>

      <form v-if="authStore.isLoggedIn" class="comment-form" @submit.prevent="submitComment">
        <textarea v-model="commentContent" required rows="3" placeholder="목격 정보나 보관 위치를 남겨주세요."></textarea>
        <button class="primary" :disabled="commentLoading" type="submit">
          {{ commentLoading ? '등록 중...' : '댓글 등록' }}
        </button>
      </form>
      <RouterLink v-else class="comment-login" :to="{ name: 'login', query: { redirect: route.fullPath } }">
        댓글을 작성하려면 로그인하세요.
      </RouterLink>

      <p v-if="commentError" class="error">{{ commentError }}</p>
      <ul class="comment-list">
        <li v-for="comment in comments" :key="comment.id" class="comment-item">
          <div>
            <strong>{{ comment.authorNickname }}</strong>
            <span>{{ comment.createdAt?.slice(0, 10) }}</span>
          </div>
          <p>{{ comment.content }}</p>
          <button
            v-if="authStore.user?.id === comment.authorId"
            class="text-button"
            type="button"
            @click="deleteComment(comment.id)"
          >
            삭제
          </button>
        </li>
      </ul>
    </section>
  </article>
</template>
