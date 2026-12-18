<script setup>
import { ref, watch } from "vue";
import { api } from "../../api.js";
import { useWorkspace } from "../../state/workspace.js";
import { useParticipationQuery } from "./useParticipationQuery.js";
import { participationStates } from "./participation.js";
import ParticipationPagination from "./ParticipationPagination.vue";

const props = defineProps({ lecture: Object, user: Object });
const { datetime } = useWorkspace();
const tabs = {
  registrations: "报名名单",
  checkins: "签到名单",
  absences: "缺席名单",
};
const tab = ref("registrations");
const page = ref(1);
const size = 10;
watch(
  [tab, () => props.lecture.id, () => props.user.id],
  () => {
    page.value = 1;
  },
  { flush: "sync" },
);
const { data, error, loading, reload } = useParticipationQuery(
  [
    tab,
    page,
    () => props.lecture.id,
    () => props.lecture.status,
    () => props.user.id,
  ],
  (signal) =>
    api(
      `/lectures/${props.lecture.id}/${tab.value}?page=${page.value}&size=${size}`,
      { signal },
    ),
);
</script>

<template>
  <h2>参与名单</h2>
  <div class="roster-controls" role="group" aria-label="选择名单">
    <AppButton
      v-for="(name, key) in tabs"
      :key="key"
      :variant="tab === key ? 'primary' : 'secondary'"
      :aria-pressed="tab === key"
      @click="tab = key"
      >{{ name }}</AppButton
    >
    <button
      type="button"
      class="text-button"
      :disabled="loading"
      @click="reload"
    >
      刷新名单
    </button>
  </div>
  <p v-if="tab === 'absences'">
    讲座开始后，系统将未签到的有效报名登记为缺席。
  </p>
  <p v-if="loading" role="status">正在加载{{ tabs[tab] }}…</p>
  <div v-else-if="error" role="alert">
    <p class="error">{{ error }}</p>
    <AppButton variant="secondary" @click="reload">重新加载</AppButton>
  </div>
  <template v-else-if="data">
    <div v-if="data.records.length" class="table-scroll">
      <table class="record-table">
        <thead>
          <tr>
            <th scope="col">学生</th>
            <th scope="col">参与状态</th>
            <th scope="col">报名时间</th>
            <th scope="col">签到时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in data.records" :key="row.id">
            <td data-label="学生">
              {{ row.studentName }} · #{{ row.studentId }}
            </td>
            <td data-label="参与状态">{{ participationStates[row.status] }}</td>
            <td data-label="报名时间">{{ datetime(row.createdAt) }}</td>
            <td data-label="签到时间">{{ datetime(row.checkedAt) }}</td>
          </tr>
        </tbody>
      </table>
    </div>
    <EmptyState v-else :title="tabs[tab] + '暂无记录'" />
    <ParticipationPagination
      :page="page"
      :size="size"
      :total="data.total"
      @change="page = $event"
    />
  </template>
</template>

<style scoped>
.roster-controls {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-block: 1rem;
}
</style>
