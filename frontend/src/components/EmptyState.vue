<script setup>
defineProps({ title: String, description: String });
</script>
<template>
  <div class="empty">
    <h2>{{ title }}</h2>
    <p v-if="description">{{ description }}</p>
    <slot />
  </div>
</template>
