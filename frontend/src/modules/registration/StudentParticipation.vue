<script setup>
import { computed, onMounted, onScopeDispose, ref } from "vue";
import { api } from "../../api.js";
import { useWorkspace } from "../../state/workspace.js";
import { useParticipationQuery } from "./useParticipationQuery.js";
import {
  actionLabels,
  participationStates,
  studentAction,
  submitParticipation,
} from "./participation.js";

const props = defineProps({ lecture: Object, user: Object });
const emit = defineEmits(["changed"]);
const { toast, datetime } = useWorkspace();
const {
  data: registration,
  error,
  loading,
  reload,
} = useParticipationQuery(
  [() => props.lecture.id, () => props.user.id],
  async (signal) => {
    const result = await api(
      `/me/registrations?lectureId=${props.lecture.id}&page=1&size=1`,
      { signal },
    );
    return result.records[0] || null;
  },
);
const now = ref(Date.now());
const saving = ref(false);
const mutationError = ref("");
const action = computed(() =>
  studentAction(props.lecture, registration.value, now.value),
);
let clock;
let active = true;
onMounted(() => {
  clock = setInterval(() => {
    now.value = Date.now();
  }, 1000);
});
onScopeDispose(() => {
  active = false;
  clearInterval(clock);
});

async function submit() {
  const current = studentAction(props.lecture, registration.value, Date.now());
  if (
    !current ||
    current !== action.value ||
    saving.value ||
    loading.value ||
    error.value
  )
    return;
  const lectureId = props.lecture.id;
  const userId = props.user.id;
  const stillHere = () =>
    active && lectureId === props.lecture.id && userId === props.user.id;
  saving.value = true;
  mutationError.value = "";
  try {
    const result = await submitParticipation(
      current,
      lectureId,
      registration.value?.id,
    );
    if (!stillHere()) return;
    registration.value = result;
    toast(
      {
        register: "报名成功",
        reregister: "重新报名成功",
        cancel: "报名已取消",
        checkin: "签到成功",
      }[current],
    );
    emit("changed");
  } catch (e) {
    if (!stillHere()) return;
    mutationError.value = e.message;
    await reload();
  } finally {
    if (stillHere()) saving.value = false;
  }
}
</script>

<template>
  <h2>我的参与</h2>
  <p v-if="loading" role="status">正在查询报名记录…</p>
  <div v-else-if="error" role="alert">
    <p class="error">{{ error }}</p>
    <AppButton variant="secondary" @click="reload">重新加载</AppButton>
  </div>
  <template v-else>
    <p>
      参与状态 ·
      <strong>{{
        participationStates[registration?.status] || "尚未报名"
      }}</strong>
    </p>
    <p v-if="registration?.checkedAt">
      签到时间 · {{ datetime(registration.checkedAt) }}
    </p>
    <p
      v-if="
        registration?.status === 'REGISTERED' &&
        !action &&
        ['REG_OPEN', 'CHECKIN_OPEN'].includes(lecture.status)
      "
    >
      签到时段为 {{ datetime(lecture.checkinOpenAt) }} 至
      {{ datetime(lecture.startAt) }}，由主办方开放签到。
    </p>
    <div class="participation-actions">
      <AppButton
        v-if="action"
        :variant="action === 'cancel' ? 'secondary' : 'primary'"
        :disabled="saving"
        @click="submit"
      >
        {{ saving ? "正在提交…" : actionLabels[action] }}
      </AppButton>
      <button
        type="button"
        class="text-button"
        :disabled="saving"
        @click="emit('changed')"
      >
        刷新状态
      </button>
      <RouterLink
        :to="{ name: 'extension', params: { key: 'my-registrations' } }"
        >查看我的活动</RouterLink
      >
    </div>
  </template>
  <p v-if="mutationError" class="error" role="alert">{{ mutationError }}</p>
</template>

<style scoped>
.participation-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 16px;
}
</style>
