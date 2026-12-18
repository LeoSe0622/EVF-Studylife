<script setup lang="ts">
import Todo from '@/components/Todo.vue'
import Timer from '@/components/Timer.vue'
</script>

<template>
  <!-- container-fluid = volle Breite, beginnt links. Ohne d-md-flex steht der Timer unter den To-Dos -->
  <div class="container-fluid py-4">
    <!-- oben: To-Do-Liste -->
    <Todo/>
    <!-- darunter: Timer -->
    <Timer/>
  </div>
</template>
