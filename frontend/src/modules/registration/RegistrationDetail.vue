<script setup>
import { api } from "../../api.js";
import BaseModal from "../../components/BaseModal.vue";
import { useWorkspace } from "../../state/workspace.js";
import { useParticipationQuery } from "./useParticipationQuery.js";
import { participationStates, recordActions } from "./participation.js";

const props = defineProps({ registrationId: Number });
defineEmits(["close"]);
const { datetime, statusNames } = useWorkspace();
const { data, loading, error, reload } = useParticipationQuery(
  () => props.registrationId,
  async (signal) => {
    const path = `/registrations/${props.registrationId}`;
    const [record, history] = await Promise.all([
      api(path, { signal }),
      api(path + "/process-records", { signal }),
    ]);
    return { record, history };
  },
);
</script>

<template>
  <BaseModal title="报名详情" large @close="$emit('close')">
    <div class="modal-body">
      <p v-if="loading" role="status">正在查询报名详情…</p>
      <div v-else-if="error" role="alert">
        <p class="error">{{ error }}</p>
        <AppButton variant="secondary" @click="reload">重新加载</AppButton>
      </div>
      <template v-else-if="data">
        <h3>{{ data.record.lectureTitle }}</h3>
        <dl class="detail-facts">
          <div>
            <dt>参与状态</dt>
            <dd>{{ participationStates[data.record.status] }}</dd>
          </div>
          <div>
            <dt>讲座状态</dt>
            <dd>{{ statusNames[data.record.lectureStatus] }}</dd>
          </div>
          <div>
            <dt>报名时间</dt>
            <dd>{{ datetime(data.record.createdAt) }}</dd>
          </div>
          <div>
            <dt>签到时间</dt>
            <dd>{{ datetime(data.record.checkedAt) }}</dd>
          </div>
          <div>
            <dt>活动场地</dt>
            <dd>{{ data.record.venueName }}</dd>
          </div>
          <div>
            <dt>开讲时间</dt>
            <dd>{{ datetime(data.record.startAt) }}</dd>
          </div>
        </dl>
        <h3>参与处理记录</h3>
        <ol v-if="data.history.length" class="history">
          <li v-for="entry in data.history" :key="entry.id">
            <strong>{{ recordActions[entry.action] || entry.action }}</strong>
            <span
              >{{ datetime(entry.createdAt) }} ·
              {{ entry.actorName || "用户 #" + entry.actorId }}</span
            >
            <p v-if="entry.remark">{{ entry.remark }}</p>
          </li>
        </ol>
        <p v-else>暂无处理记录。</p>
        <RouterLink
          v-if="data.record.lectureStatus !== 'CANCELLED'"
          :to="{ name: 'lecture', params: { id: data.record.lectureId } }"
          >查看讲座详情</RouterLink
        >
      </template>
    </div>
  </BaseModal>
</template>

<style scoped>
.history {
  padding-inline-start: 1.3rem;
}
.history li {
  margin-block: 0.75rem;
  overflow-wrap: anywhere;
}
.history span {
  display: block;
  color: var(--muted);
}
.history p {
  margin: 0.25rem 0 0;
}
</style>
