<script setup>
defineProps({
  variant: { type: String, default: "primary" },
  type: String,
  disabled: Boolean,
});
</script>
<template>
  <button :class="variant" :type="type" :disabled="disabled"><slot /></button>
</template>
