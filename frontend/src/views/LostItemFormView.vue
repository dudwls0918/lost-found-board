<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '@/api/axios'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => Boolean(route.params.id))

const form = ref({
  title: '',
  category: '',
  place: '',
  eventDate: '',
  contact: '',
  status: 'LOST',
  description: '',
  imageUrl: '',
})
const loading = ref(false)
const error = ref('')
const selectedImage = ref(null)
const imagePreview = ref('')

function handleImageChange(event) {
  const file = event.target.files?.[0]
  selectedImage.value = file || null

  if (imagePreview.value && imagePreview.value.startsWith('blob:')) {
    URL.revokeObjectURL(imagePreview.value)
  }

  imagePreview.value = file ? URL.createObjectURL(file) : form.value.imageUrl
}

function buildPayload() {
  const formData = new FormData()
  const { imageUrl, ...request } = form.value
  formData.append(
    'request',
    new Blob([JSON.stringify(request)], {
      type: 'application/json',
    }),
  )

  if (selectedImage.value) {
    formData.append('image', selectedImage.value)
  }

  return formData
}

async function fetchItem() {
  if (!isEdit.value) return

  loading.value = true
  error.value = ''

  try {
    const { data } = await api.get(`/lost-items/${route.params.id}`)
    form.value = {
      title: data.title,
      category: data.category,
      place: data.place,
      eventDate: data.eventDate,
      contact: data.contact,
      status: data.status,
      description: data.description,
      imageUrl: data.imageUrl || '',
    }
    imagePreview.value = data.imageUrl || ''
  } catch (exception) {
    error.value = exception.response?.data?.message || '게시글을 불러오지 못했습니다.'
  } finally {
    loading.value = false
  }
}

async function submit() {
  loading.value = true
  error.value = ''

  try {
    if (isEdit.value) {
      await api.put(`/lost-items/${route.params.id}`, buildPayload())
      await router.push(`/lost-items/${route.params.id}`)
    } else {
      const { data } = await api.post('/lost-items', buildPayload())
      await router.push(`/lost-items/${data.id}`)
    }
  } catch (exception) {
    error.value = exception.response?.data?.message || '분실물 게시글을 저장하지 못했습니다.'
  } finally {
    loading.value = false
  }
}

onMounted(fetchItem)

onBeforeUnmount(() => {
  if (imagePreview.value && imagePreview.value.startsWith('blob:')) {
    URL.revokeObjectURL(imagePreview.value)
  }
})
</script>

<template>
  <section class="panel form-panel">
    <div class="panel-title">
      <span class="eyebrow">게시글 작성</span>
      <h1>{{ isEdit ? '분실물 게시글 수정' : '분실물 게시글 등록' }}</h1>
    </div>

    <form class="form" @submit.prevent="submit">
      <div class="form-row">
        <label>
          상태
          <select v-model="form.status" required>
            <option value="LOST">잃어버렸어요</option>
            <option value="FOUND">주웠어요</option>
            <option value="RESOLVED">해결 완료</option>
          </select>
        </label>
        <label>
          분실/습득 날짜
          <input v-model="form.eventDate" required type="date" />
        </label>
      </div>

      <label>
        제목
        <input v-model="form.title" required maxlength="150" placeholder="예: 검은색 지갑을 찾습니다" />
      </label>

      <div class="form-row">
        <label>
          분류
          <input v-model="form.category" required maxlength="40" placeholder="예: 지갑, 학생증, 이어폰" />
        </label>
        <label>
          장소
          <input v-model="form.place" required maxlength="150" placeholder="예: 도서관 2층" />
        </label>
      </div>

      <label>
        연락처
        <input v-model="form.contact" required maxlength="100" placeholder="예: 010-0000-0000 또는 이메일" />
      </label>

      <label>
        상세 설명
        <textarea v-model="form.description" required rows="8" placeholder="색상, 특징, 보관 위치 등을 적어주세요."></textarea>
      </label>

      <label>
        사진 첨부
        <input accept="image/*" type="file" @change="handleImageChange" />
      </label>

      <div v-if="imagePreview" class="image-preview">
        <img :src="imagePreview" alt="첨부 사진 미리보기" />
      </div>

      <p v-if="error" class="error">{{ error }}</p>
      <button class="primary" :disabled="loading" type="submit">
        {{ loading ? '저장 중...' : '저장' }}
      </button>
    </form>
  </section>
</template>
