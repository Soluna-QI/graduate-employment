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
/* App.vue不再定义全局样式，所有全局样式在style.css中 */
</style>
