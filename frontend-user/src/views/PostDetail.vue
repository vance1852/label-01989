<template>
  <div class="post-detail" v-if="post">
    <h1>{{ post.title }}</h1>
    <div class="meta">{{ post.date }}</div>
    <div class="content">{{ post.content }}</div>
    <router-link to="/" style="display: inline-block; margin-top: 24px; color: #2563eb;">
      &larr; Back to Home
    </router-link>
  </div>
  <div v-else style="padding: 32px; color: #999;">Post not found.</div>
</template>

<script>
import { posts } from '../data/posts.js';

export default {
  name: 'PostDetail',
  computed: {
    post() {
      const id = Number(this.$route.params.id);
      return posts.find((p) => p.id === id);
    },
  },
};
</script>