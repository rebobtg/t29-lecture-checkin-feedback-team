<script setup>
defineProps({ status: String });
const labels = {
  DRAFT: "草稿",
  REG_OPEN: "报名中",
  CHECKIN_OPEN: "签到中",
  IN_PROGRESS: "进行中",
  FEEDBACK_OPEN: "反馈中",
  CLOSED: "已结束",
  CANCELLED: "已取消",
};
</script>
<template>
  <span class="badge" :class="status">{{ labels[status] || "未知状态" }}</span>
</template>
