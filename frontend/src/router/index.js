import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Tables from '../views/Tables.vue'
import Users from '../views/Users.vue'
import History from '../views/QueryHistory.vue'
import Permission from '../views/Permission.vue'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: Login },
  { path: '/tables', component: Tables, meta: { requiresAuth: true } },
  { path: '/history', component: History, meta: { requiresAuth: true } },
  { path: '/permission', component: Permission, meta: { requiresAuth: true } },
  { path: '/users', component: Users, meta: { requiresAuth: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
