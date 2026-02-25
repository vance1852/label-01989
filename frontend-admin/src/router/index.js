import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/articles',
    children: [
      { path: 'articles', name: 'Articles', component: () => import('../views/Articles.vue') },
      { path: 'articles/edit/:id?', name: 'ArticleEdit', component: () => import('../views/ArticleEdit.vue') },
      { path: 'categories', name: 'Categories', component: () => import('../views/Categories.vue') },
      { path: 'tags', name: 'Tags', component: () => import('../views/Tags.vue') },
      { path: 'users', name: 'Users', component: () => import('../views/Users.vue') },
      { path: 'comments', name: 'Comments', component: () => import('../views/Comments.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
