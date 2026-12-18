<script setup>
import { computed, reactive, ref, watch } from "vue";
import AppButton from "../../components/AppButton.vue";
import EmptyState from "../../components/EmptyState.vue";
import FeedbackPager from "./FeedbackPager.vue";
import { defaultTrendWindow, displayTime, feedbackApi, formatFeedbackRate } from "./feedback.js";

const props = defineProps({ user: { type: Object, required: true } });
const PAGE_SIZE = 10;
const administrator = computed(() => props.user.role === "ADMIN");
const dates = reactive(defaultTrendWindow());
const requestedDates = ref({ ...dates });
const page = ref(1);
const refresh = ref(0);
const loading = ref(true);
const error = ref("");
const overview = ref(null);
const trend = ref([]);
const records = ref([]);
const total = ref(0);
const maximum = computed(() =>
  Math.max(1, ...trend.value.flatMap((point) => [
    point.lectureCount, point.registrationCount, point.checkinCount,
  ])),
);

watch([administrator, requestedDates, page, refresh], async (_, __, onCleanup) => {
  const controller = new AbortController();
  onCleanup(() => controller.abort());
  loading.value = true;
  error.value = "";
  try {
    if (administrator.value) {
      const [metrics, points] = await Promise.all([
        feedbackApi.overview(controller.signal),
        feedbackApi.trend(requestedDates.value, controller.signal),
      ]);
      overview.value = metrics;
      trend.value = points;
    } else {
      const result = await feedbackApi.organizerStats({ pageNum: page.value, pageSize: PAGE_SIZE }, controller.signal);
      records.value = result.records;
      total.value = result.total;
    }
  } catch (cause) {
    if (!controller.signal.aborted) error.value = cause.message;
  } finally {
    if (!controller.signal.aborted) loading.value = false;
  }
}, { immediate: true });
</script>

<template>
  <div class="feedback-module">
    <header class="feedback-heading neo-heading">
      <div>
        <h1>{{ administrator ? "平台统计" : "讲座统计" }}</h1>
        <p>{{ administrator ? "查看全平台应到、签到与反馈数据。" : "查看本人讲座的到场情况与反馈。" }}</p>
      </div>
    </header>
    <p v-if="error" class="feedback-error" role="alert">
      {{ error }}
      <AppButton variant="secondary" @click="refresh += 1">重试</AppButton>
    </p>
    <p v-else-if="loading" role="status">正在加载统计…</p>
    <template v-if="administrator">
      <section v-if="overview" class="feedback-surface" aria-labelledby="overview-title">
        <h2 id="overview-title">平台概览</h2>
        <dl class="feedback-metrics">
          <div><dt>讲座</dt><dd>{{ overview.lectureTotal }}</dd></div>
          <div><dt>应到</dt><dd>{{ overview.registrationTotal }}</dd></div>
          <div><dt>签到</dt><dd>{{ overview.checkinTotal }}</dd></div>
          <div><dt>到场率</dt><dd>{{ formatFeedbackRate(overview.attendanceRate) }}</dd></div>
          <div><dt>反馈数</dt><dd>{{ overview.feedbackTotal }}</dd></div>
          <div><dt>平均评分</dt><dd>{{ overview.avgRating ?? "暂无数据" }}</dd></div>
        </dl>
      </section>
      <section class="feedback-surface" aria-labelledby="trend-title">
        <h2 id="trend-title">讲座、报名与签到趋势</h2>
        <form class="feedback-actions" @submit.prevent="requestedDates = { ...dates }">
          <label class="feedback-inline">开始日期 <input v-model="dates.startDate" type="date" :max="dates.endDate" required /></label>
          <label class="feedback-inline">结束日期 <input v-model="dates.endDate" type="date" :min="dates.startDate" required /></label>
          <label class="feedback-inline">
            汇总粒度
            <select v-model="dates.granularity"><option value="day">按日</option><option value="week">按周</option></select>
          </label>
          <AppButton type="submit" variant="secondary">查询</AppButton>
        </form>
        <EmptyState v-if="!loading && !error && !trend.length" title="所选日期暂无统计数据" />
        <div v-if="trend.length && !error" class="feedback-table">
          <table>
            <thead><tr><th scope="col">日期</th><th scope="col">讲座数</th><th scope="col">报名数</th><th scope="col">签到数</th></tr></thead>
            <tbody>
              <tr v-for="point in trend" :key="point.date">
                <th scope="row">{{ point.label || point.date }}</th>
                <td><span>{{ point.lectureCount }}</span><meter :value="point.lectureCount" :max="maximum" aria-label="讲座数" /></td>
                <td><span>{{ point.registrationCount }}</span><meter :value="point.registrationCount" :max="maximum" aria-label="报名数" /></td>
                <td><span>{{ point.checkinCount }}</span><meter :value="point.checkinCount" :max="maximum" aria-label="签到数" /></td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </template>
    <section v-else class="feedback-surface" aria-labelledby="organizer-statistics-title">
      <h2 id="organizer-statistics-title">本人讲座</h2>
      <EmptyState v-if="!loading && !error && !records.length" title="暂无讲座统计" />
      <div v-if="records.length && !error" class="feedback-table">
        <table>
          <thead><tr><th scope="col">讲座</th><th scope="col">应到</th><th scope="col">签到</th><th scope="col">到场率</th><th scope="col">反馈</th></tr></thead>
          <tbody>
            <tr v-for="item in records" :key="item.lectureId">
              <th scope="row">
                <RouterLink :to="{ name: 'lecture', params: { id: item.lectureId } }">{{ item.title }}</RouterLink>
                <small>{{ displayTime(item.startTime) }} · {{ item.venueName }}</small>
              </th>
              <td>{{ item.registrationBase }}</td><td>{{ item.checkinCount }}</td>
              <td>{{ formatFeedbackRate(item.attendanceRate) }}</td><td>{{ item.feedbackCount }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <FeedbackPager :page="page" :size="PAGE_SIZE" :total="total" @page="page = $event" />
    </section>
  </div>
</template>
