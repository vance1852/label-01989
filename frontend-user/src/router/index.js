import { createRouter, createWebHistory } from 'vue-router';
import Home from '../views/Home.vue';
import Article from '../views/Article.vue';
import Login from '../views/Login.vue';
import Register from '../views/Register.vue';
import Write from '../views/Write.vue';
import MyArticles from '../views/MyArticles.vue';
import MyFavorites from '../views/MyFavorites.vue';

const routes = [
  { path: '/', component: Home },
  { path: '/article/:id', component: Article },
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  { path: '/write', component: Write },
  { path: '/write/:id', component: Write },
  { path: '/my-articles', component: MyArticles },
  { path: '/my-favorites', component: MyFavorites },
];

export default createRouter({
  history: createWebHistory(),
  routes,
});