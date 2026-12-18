<script setup lang="ts">
import Todo from '@/components/Todo.vue'
import Timer from '@/components/Timer.vue'
</script>

<template>
  <!-- page = schwarze Box wie bei der Vorratsliste, data-bs-theme="dark" = Bootstrap dunkel -->
  <div class="page" data-bs-theme="dark">
    <!-- Timer steht unter den To-Dos -->
    <div class="container py-4">
      <!-- oben: To-Do-Liste -->
      <Todo/>
      <!-- darunter: Timer -->
      <Timer/>
    </div>
  </div>
</template>

<style scoped>
/* schwarze Box wie in StockList.vue */
.page {
  background-color: #121212;
  color: #ffffff;
  font-family: Arial, sans-serif;
  min-height: 100vh;
  padding: 20px;
  box-sizing: border-box;
}
</style>
