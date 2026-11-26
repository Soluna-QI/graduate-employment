<template>
  <div id="app">
    <router-view />
    <Toast />
    <Loading />
  </div>
</template>

<script setup>
import Toast from './components/Toast.vue'
import Loading from './components/Loading.vue'
</script>

<style>
/* App.vue no longer defines global styles; all global styles live in style.css */
</style>
