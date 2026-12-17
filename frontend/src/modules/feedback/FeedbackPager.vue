<script setup>
import { computed } from "vue";
import AppButton from "../../components/AppButton.vue";

const props = defineProps({
  page: { type: Number, required: true },
  size: { type: Number, required: true },
  total: { type: Number, required: true },
});
defineEmits(["page"]);
const last = computed(() => Math.max(1, Math.ceil(props.total / props.size)));
</script>

<template>
  <nav v-if="last > 1" class="feedback-actions" aria-label="分页">
    <AppButton variant="secondary" :disabled="page <= 1" @click="$emit('page', page - 1)">
      上一页
    </AppButton>
    <span>第 {{ page }} / {{ last }} 页</span>
    <AppButton variant="secondary" :disabled="page >= last" @click="$emit('page', page + 1)">
      下一页
    </AppButton>
  </nav>
</template>
