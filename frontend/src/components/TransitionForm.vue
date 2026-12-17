<script setup>
import { useWorkspace } from "../state/workspace";

const {
  transition,
  selected,
  actionLabels,
  transitionAction,
  remark,
  fieldError,
  closeModal,
  busy,
} = useWorkspace();
</script>
<template>
  <form @submit.prevent="transition">
    <div class="modal-body">
      <p>
        即将对「{{ selected.title }}」执行{{ actionLabels[transitionAction] }}。
      </p>
      <p class="muted">操作会检查当前权限和活动时间，并记录状态变化。</p>
      <label
        >操作备注<textarea
          v-model="remark"
          required
          maxlength="300"
          rows="3"
          placeholder="说明本次操作原因，便于后续追溯"
        ></textarea>
      </label>
      <div v-if="fieldError" class="error" role="alert">
        {{ fieldError }}
      </div>
    </div>
    <div class="modal-foot">
      <AppButton type="button" variant="secondary" @click="closeModal"
        >返回</AppButton
      ><AppButton
        variant="primary"
        :class="{ danger: transitionAction === 'CANCEL' }"
        :disabled="busy"
      >
        {{ busy ? "处理中…" : "确认" + actionLabels[transitionAction] }}
      </AppButton>
    </div>
  </form>
</template>
