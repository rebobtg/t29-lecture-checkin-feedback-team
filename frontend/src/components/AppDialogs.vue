<script setup>
import BaseModal from "./BaseModal.vue";
import LectureForm from "./LectureForm.vue";
import TransitionForm from "./TransitionForm.vue";
import VenueForm from "./VenueForm.vue";
import UserPermissionForm from "./UserPermissionForm.vue";
import { computed } from "vue";
import { useWorkspace } from "../state/workspace";
const {
  modal,
  editingId,
  actionLabels,
  transitionAction,
  closeModal,
  busy,
  discardPrompt,
  settleLeave,
} = useWorkspace();
const title = computed(() =>
  modal.value === "lecture"
    ? editingId.value
      ? "编辑讲座草稿"
      : "创建一场新讲座"
    : modal.value === "transition"
      ? actionLabels[transitionAction.value]
      : modal.value === "venue"
        ? editingId.value
          ? "编辑场地"
          : "新增场地"
        : "调整用户权限",
);
</script>
<template>
  <BaseModal
    v-if="modal"
    :inert="discardPrompt"
    :title="title"
    :large="modal === 'lecture'"
    :disabled="busy"
    @close="closeModal"
    ><LectureForm v-if="modal === 'lecture'" /><TransitionForm
      v-else-if="modal === 'transition'" /><VenueForm
      v-else-if="modal === 'venue'" /><UserPermissionForm v-else
  /></BaseModal>
  <BaseModal
    v-if="discardPrompt"
    title="放弃未保存的修改？"
    @close="settleLeave(false)"
    ><div class="discard-content">
      <p>
        修改尚未提交。继续编辑可以保留当前内容；放弃修改将清除这次输入和对应临时草稿。
      </p>
      <div class="discard-actions">
        <AppButton variant="secondary" @click="settleLeave(true)"
          >放弃修改</AppButton
        ><AppButton variant="primary" @click="settleLeave(false)"
          >继续编辑</AppButton
        >
      </div>
    </div></BaseModal
  >
</template>
