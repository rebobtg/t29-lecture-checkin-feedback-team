<script setup>
import { ref, watch } from "vue";
import { feedbackApi } from "./feedback.js";

const props = defineProps({ lecture: { type: Object, required: true } });
const canReview = ref(false);
watch(() => [props.lecture.id, props.lecture.status], async ([id, status], _, onCleanup) => {
  canReview.value = false;
  if (status !== "FEEDBACK_OPEN") return;
  const controller = new AbortController();
  onCleanup(() => controller.abort());
  try {
    const pending = await feedbackApi.pending(controller.signal);
    if (!controller.signal.aborted) canReview.value = pending.some((item) => item.lectureId === id);
  } catch {
    // 独立反馈页面显示详细错误与重试入口。
  }
}, { immediate: true });
</script>

<template>
  <div v-if="canReview" class="feedback-actions">
    <RouterLink class="secondary" :to="{ name: 'extension', params: { key: 'my-feedback' }, query: { lecture: lecture.id } }">
      前往填写反馈
    </RouterLink>
  </div>
</template>
