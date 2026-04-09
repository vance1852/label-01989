import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('../views/Home.vue') },
      { path: 'login', name: 'Login', component: () => import('../views/Login.vue') },
      { path: 'register', name: 'Register', component: () => import('../views/Register.vue') },
      { path: 'article/:id', name: 'Article', component: () => import('../views/Article.vue') },
      { path: 'write', name: 'Write', component: () => import('../views/Write.vue'), meta: { auth: true } },
      { path: 'write/:id', name: 'Edit', component: () => import('../views/Write.vue'), meta: { auth: true } },
      { path: 'my-articles', name: 'MyArticles', component: () => import('../views/MyArticles.vue'), meta: { auth: true } },
      { path: 'my-favorites', name: 'MyFavorites', component: () => import('../views/MyFavorites.vue'), meta: { auth: true } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('blog_token')
  if (to.meta.auth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
