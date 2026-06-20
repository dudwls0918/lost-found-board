import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import LoginView from '@/views/LoginView.vue'
import LostItemDetailView from '@/views/LostItemDetailView.vue'
import LostItemFormView from '@/views/LostItemFormView.vue'
import LostItemListView from '@/views/LostItemListView.vue'
import MyPageView from '@/views/MyPageView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'lost-items', component: LostItemListView },
    { path: '/login', name: 'login', component: LoginView },
    {
      path: '/mypage',
      name: 'mypage',
      component: MyPageView,
      meta: { requiresAuth: true },
    },
    { path: '/lost-items/:id', name: 'lost-item-detail', component: LostItemDetailView },
    {
      path: '/lost-items/new',
      name: 'lost-item-new',
      component: LostItemFormView,
      meta: { requiresAuth: true },
    },
    {
      path: '/lost-items/:id/edit',
      name: 'lost-item-edit',
      component: LostItemFormView,
      meta: { requiresAuth: true },
    },
  ],
})

router.beforeEach((to) => {
  const authStore = useAuthStore()
  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
})

export default router
