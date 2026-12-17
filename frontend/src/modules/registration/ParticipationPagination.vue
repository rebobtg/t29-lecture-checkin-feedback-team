<script setup>
import { ChevronLeft, ChevronRight } from "lucide-vue-next";
defineProps({ page: Number, size: Number, total: Number });
defineEmits(["change"]);
</script>
<template>
  <nav class="pagination" aria-label="参与记录分页">
    <span>共 {{ total }} 条记录</span>
    <div>
      <button
        type="button"
        aria-label="上一页"
        :disabled="page <= 1"
        @click="$emit('change', page - 1)"
      >
        <ChevronLeft :size="17" aria-hidden="true" />
      </button>
      <span>第 {{ page }} 页</span>
      <button
        type="button"
        aria-label="下一页"
        :disabled="page * size >= total"
        @click="$emit('change', page + 1)"
      >
        <ChevronRight :size="17" aria-hidden="true" />
      </button>
    </div>
  </nav>
</template>
