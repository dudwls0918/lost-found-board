<script setup>
import { computed, onMounted, ref } from 'vue'
import api from '@/api/axios'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const items = ref([])
const loading = ref(false)
const error = ref('')

const summary = computed(() => ({
  total: items.value.length,
  lost: items.value.filter((item) => item.status === 'LOST').length,
  found: items.value.filter((item) => item.status === 'FOUND').length,
  resolved: items.value.filter((item) => item.status === 'RESOLVED').length,
}))

function statusLabel(status) {
  return {
    LOST: '분실',
    FOUND: '습득',
    RESOLVED: '완료',
  }[status] || status
}

async function fetchMyItems() {
  loading.value = true
  error.value = ''

  try {
    const { data } = await api.get('/lost-items/me')
    items.value = data
  } catch (exception) {
    error.value = exception.response?.data?.message || '내 게시글을 불러오지 못했습니다.'
  } finally {
    loading.value = false
  }
}

onMounted(fetchMyItems)
</script>

<template>
  <section class="panel my-page">
    <div class="panel-title">
      <span class="eyebrow">My Page</span>
      <h1>마이페이지</h1>
      <p>{{ authStore.user?.nickname }}님이 등록한 게시글 현황입니다.</p>
    </div>

    <section class="summary-grid" aria-label="내 게시글 현황">
      <div>
        <span>전체</span>
        <strong>{{ summary.total }}</strong>
      </div>
      <div>
        <span>분실</span>
        <strong>{{ summary.lost }}</strong>
      </div>
      <div>
        <span>습득</span>
        <strong>{{ summary.found }}</strong>
      </div>
      <div>
        <span>완료</span>
        <strong>{{ summary.resolved }}</strong>
      </div>
    </section>

    <p v-if="loading" class="notice">불러오는 중...</p>
    <p v-else-if="error" class="error">{{ error }}</p>
    <section v-else-if="items.length === 0" class="empty-state flat">
      <h2>아직 등록한 게시글이 없습니다</h2>
      <p>분실물이나 습득물을 등록하면 이곳에서 한 번에 확인할 수 있습니다.</p>
      <RouterLink class="secondary link-button" to="/lost-items/new">게시글 등록</RouterLink>
    </section>

    <ul v-else class="item-list">
      <li v-for="item in items" :key="item.id" class="item-card">
        <RouterLink :to="`/lost-items/${item.id}`">
          <div class="item-card-layout">
            <img v-if="item.imageUrl" class="item-thumb" :src="item.imageUrl" alt="첨부 사진" />
            <div v-else class="item-thumb placeholder">No Image</div>
            <div>
              <div class="item-card-top">
                <span class="status" :class="item.status.toLowerCase()">{{ statusLabel(item.status) }}</span>
                <span class="category">{{ item.category }}</span>
              </div>
              <h2>{{ item.title }}</h2>
              <p>{{ item.description }}</p>
              <dl>
                <div>
                  <dt>장소</dt>
                  <dd>{{ item.place }}</dd>
                </div>
                <div>
                  <dt>날짜</dt>
                  <dd>{{ item.eventDate }}</dd>
                </div>
                <div>
                  <dt>수정일</dt>
                  <dd>{{ item.updatedAt?.slice(0, 10) }}</dd>
                </div>
              </dl>
            </div>
          </div>
        </RouterLink>
      </li>
    </ul>
  </section>
</template>
