<template>
  <div>
    <nav class="navbar">
      <router-link to="/" class="navbar-brand">My Blog</router-link>
      <div class="navbar-links">
        <router-link to="/">Home</router-link>
        <router-link to="/about">About</router-link>
        <!-- No theme toggle button exists yet -->
      </div>
    </nav>
    <div class="container">
      <router-view />
    </div>
  </div>
</template>

<script>
export default {
  name: 'App',
};
</script>