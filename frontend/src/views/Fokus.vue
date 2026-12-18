<script setup lang="ts">
import Todo from '@/components/Todo.vue'
import Timer from '@/components/Timer.vue'
</script>

<template>
  <!-- d-md-flex = ab Tablet-Breite nebeneinander, gap-5 = Abstand dazwischen -->
  <div class="container py-4 d-md-flex gap-5">
    <!-- linke Seite: To-Do-Liste -->
    <Todo/>
    <!-- rechte Seite: Timer -->
    <Timer/>
  </div>
</template>
