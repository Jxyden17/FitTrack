import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/home/HomeView.vue'
import WeightLogView from '../views/weight/WeightLogView.vue'
import InsightsView from '../views/insights/InsightsView.vue'
import LoginView from '../views/auth/LoginView.vue'
import RegisterView from '../views/auth/RegisterView.vue'
import { useAuth } from '../shared/composables/useAuth'

const routes = [
  { path: '/', name: 'home', component: HomeView },
  { path: '/weight', name: 'weight', component: WeightLogView },
  { path: '/insights', name: 'insights', component: InsightsView },
  { path: '/login', name: 'login', component: LoginView, meta: { public: true } },
  { path: '/register', name: 'register', component: RegisterView, meta: { public: true } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

router.beforeEach(async (to) => {
  const auth = useAuth()
  await auth.bootstrapAuth()

  if (to.meta.public && auth.isAuthenticated.value) {
    const redirectTarget =
      typeof to.query.redirect === 'string' && to.query.redirect.startsWith('/')
        ? to.query.redirect
        : '/'

    return redirectTarget
  }

  if (!to.meta.public && !auth.isAuthenticated.value) {
    return {
      name: 'login',
      query: { redirect: to.fullPath },
    }
  }

  return true
})

export default router
