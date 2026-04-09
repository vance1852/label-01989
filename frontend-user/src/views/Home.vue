<template>
  <div>
    <h1 style="margin-bottom: 24px; color: #111827;">Latest Posts</h1>
    <div v-for="post in posts" :key="post.id" class="post-card">
      <h2><router-link :to="`/post/${post.id}`">{{ post.title }}</router-link></h2>
      <div class="meta">{{ post.date }}</div>
      <div class="excerpt">{{ post.excerpt }}</div>
    </div>
  </div>
</template>

<script>
import { posts } from '../data/posts.js';

export default {
  name: 'Home',
  data() {
    return { posts };
  },
};
</script>