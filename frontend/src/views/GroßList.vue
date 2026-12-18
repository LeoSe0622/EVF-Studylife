<script setup lang="ts">

import Einkaufsliste from "@/components/Einkaufsliste.vue";
</script>

<template>
  <!-- page = schwarze Box wie bei der Vorratsliste, data-bs-theme="dark" = Bootstrap dunkel -->
  <div class="page" data-bs-theme="dark">
    <Einkaufsliste />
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
