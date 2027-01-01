import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import { LoginCallback,navigationGuard } from '@okta/okta-vue'
import LoginView from '../views/Login.vue'

//
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
    },
    {
      path: '/Dashboard',
      name: 'Dashboard',
      meta: { requiresAuth: true },
      // route level code-splitting
      // this generates a separate chunk (About.[hash].js) for this route
      // which is lazy-loaded when the route is visited.
      component: () => import('../views/AboutView.vue'),
    },

    {
      path: '/Stocklist',
      name: 'StockList',
      meta: { requiresAuth: true },
      component: () => import('../views/StockList.vue'),
    },
    {
      path: '/Fokus',
      name: 'Fokus',
      meta: { requiresAuth: true },
      component: () => import('../views/Fokus.vue'),
    },

    {
      path: '/GList',
      name: 'List',
      meta: { requiresAuth: true },
      component: () => import('../views/GroßList.vue'),
    },
    {
      path: '/login',
      component: LoginView
    },
    {
      //schließt die authentisierung ab und schickt einen zu er Seite zurück die man eigentlich aufrufen wollte
      path: '/login/callback',
      component: LoginCallback
    },
  ],
})
router.beforeEach(navigationGuard)
export default router
