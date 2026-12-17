<script setup>
import { computed, ref, watch } from "vue";
import { pickCover } from "./domain/covers";
const props = defineProps({
  category: String,
  title: String,
  coverKey: String,
  priority: Boolean,
});
const failed = ref(false);
const photo = computed(() =>
  pickCover(props.coverKey, props.category, props.title),
);
watch(
  () => photo.value.src,
  () => (failed.value = false),
);
</script>
<template>
  <div class="lecture-photo" :class="photo.key" aria-hidden="true">
    <img
      v-if="!failed"
      :src="photo.src"
      alt=""
      :width="photo.width"
      :height="photo.height"
      :loading="priority ? 'eager' : 'lazy'"
      :fetchpriority="priority ? 'high' : 'auto'"
      decoding="async"
      @error="failed = true"
    /><span v-else class="photo-fallback">{{ category }}</span>
  </div>
</template>
