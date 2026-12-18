<script setup>
import { ref, watch } from "vue";
import { api } from "../../api.js";
import { useWorkspace } from "../../state/workspace.js";
import { useParticipationQuery } from "./useParticipationQuery.js";
import { participationStates } from "./participation.js";
import ParticipationPagination from "./ParticipationPagination.vue";
import RegistrationDetail from "./RegistrationDetail.vue";

const props = defineProps({ user: Object });
const { datetime } = useWorkspace();
const page = ref(1);
const size = ref(10);
const status = ref("");
const detailId = ref(null);
watch(
  [status, size, () => props.user.id],
  () => {
    page.value = 1;
    detailId.value = null;
  },
  { flush: "sync" },
);
const {
  data: overview,
  error: overviewError,
  loading: overviewLoading,
  reload: reloadOverview,
} = useParticipationQuery(
  () => props.user.id,
  (signal) => api("/me/registrations/overview", { signal }),
);
const {
  data: list,
  error,
  loading,
  reload,
} = useParticipationQuery(
  [() => props.user.id, page, size, status],
  (signal) => {
    const params = new URLSearchParams({ page: page.value, size: size.value });
    if (status.value) params.set("status", status.value);
    return api("/me/registrations?" + params, { signal });
  },
);
const counters = {
  total: "全部报名",
  registered: "已报名",
  checkedIn: "已签到",
  attended: "已到场",
  noShow: "缺席",
  cancelled: "已取消",
};
</script>

<template>
  <header class="page-heading neo-heading">
    <div>
      <h1>我的活动</h1>
      <p>查看讲座报名、签到与到场记录。</p>
    </div>
  </header>
  <section
    class="panel activity-summary"
    aria-labelledby="activity-summary-heading"
  >
    <h2 id="activity-summary-heading">活动概览</h2>
    <p v-if="overviewLoading" role="status">正在加载活动概览…</p>
    <div v-else-if="overviewError" role="alert">
      <p class="error">{{ overviewError }}</p>
      <AppButton variant="secondary" @click="reloadOverview"
        >重新加载概览</AppButton
      >
    </div>
    <template v-else-if="overview">
      <dl class="totals">
        <div v-for="(label, key) in counters" :key="key">
          <dt>{{ label }}</dt>
          <dd>{{ overview[key] }}</dd>
        </div>
      </dl>
      <p v-if="overview.next" class="activity-next">
        下一场活动 ·
        <RouterLink
          :to="{ name: 'lecture', params: { id: overview.next.lectureId } }"
          >{{ overview.next.lectureTitle }}</RouterLink
        >
        · {{ datetime(overview.next.startAt) }}
      </p>
      <p v-else class="activity-next">暂无即将开始的活动。</p>
    </template>
  </section>
  <section
    class="panel activity-records"
    aria-labelledby="activity-records-heading"
  >
    <h2 id="activity-records-heading">报名记录</h2>
    <div class="filter-bar">
      <label
        >参与状态
        <select v-model="status">
          <option value="">全部状态</option>
          <option
            v-for="(name, key) in participationStates"
            :key="key"
            :value="key"
          >
            {{ name }}
          </option>
        </select>
      </label>
      <label
        >每页记录
        <select v-model.number="size">
          <option v-for="n in [1, 10, 20, 50]" :key="n" :value="n">
            {{ n }} 条
          </option>
        </select>
      </label>
    </div>
    <p v-if="loading" role="status">正在查询报名记录…</p>
    <div v-else-if="error" role="alert">
      <p class="error">{{ error }}</p>
      <AppButton variant="secondary" @click="reload">重新加载列表</AppButton>
    </div>
    <template v-else-if="list">
      <div v-if="list.records.length" class="table-scroll">
        <table>
          <thead>
            <tr>
              <th>讲座</th>
              <th>开讲时间</th>
              <th>参与状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in list.records" :key="row.id">
              <td>
                <span v-if="row.lectureStatus === 'CANCELLED'"
                  >{{ row.lectureTitle }}（讲座已取消）</span
                >
                <RouterLink
                  v-else
                  :to="{ name: 'lecture', params: { id: row.lectureId } }"
                  >{{ row.lectureTitle }}</RouterLink
                >
              </td>
              <td>{{ datetime(row.startAt) }}</td>
              <td>
                <span class="activity-state" :data-state="row.status">
                  {{ participationStates[row.status] }}
                </span>
              </td>
              <td>
                <button
                  type="button"
                  class="text-button"
                  @click="detailId = row.id"
                >
                  报名详情
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <EmptyState v-else title="没有符合条件的报名记录" />
      <ParticipationPagination
        :page="page"
        :size="size"
        :total="list.total"
        @change="page = $event"
      />
    </template>
  </section>
  <RegistrationDetail
    v-if="detailId"
    class="registration-dialog"
    :registration-id="detailId"
    @close="detailId = null"
  />
</template>
