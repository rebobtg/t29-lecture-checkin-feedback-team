<script setup>
import { reactive, ref, watch } from "vue";
import AppButton from "../../components/AppButton.vue";
import EmptyState from "../../components/EmptyState.vue";
import FeedbackPager from "./FeedbackPager.vue";
import { displayTime, feedbackApi, formatFeedbackRate } from "./feedback.js";

const props = defineProps({ lecture: { type: Object, required: true } });
const PAGE_SIZE = 10;
const filters = reactive({ rating: "", hasReply: "" });
const activeFilters = ref({});
const page = ref(1);
const refresh = ref(0);
const stats = ref(null);
const data = ref(null);
const loading = ref(true);
const error = ref("");
const replying = ref(null);
const draft = ref("");
const sending = ref(false);
const replyError = ref("");
const message = ref("");

watch(() => props.lecture.id, () => {
  stats.value = null;
  data.value = null;
  page.value = 1;
  replying.value = null;
  message.value = "";
});

watch([() => props.lecture.id, page, activeFilters, refresh], async (_, __, onCleanup) => {
  const controller = new AbortController();
  onCleanup(() => controller.abort());
  loading.value = true;
  error.value = "";
  try {
    const [lectureStats, feedbackPage] = await Promise.all([
      feedbackApi.lectureStats(props.lecture.id, controller.signal),
      feedbackApi.forLecture(
        props.lecture.id,
        { pageNum: page.value, pageSize: PAGE_SIZE, ...activeFilters.value },
        controller.signal,
      ),
    ]);
    stats.value = lectureStats;
    data.value = feedbackPage;
  } catch (cause) {
    if (!controller.signal.aborted) error.value = cause.message;
  } finally {
    if (!controller.signal.aborted) loading.value = false;
  }
}, { immediate: true });

function filter() {
  page.value = 1;
  activeFilters.value = { ...filters };
}

function editReply(id) {
  replying.value = replying.value === id ? null : id;
  draft.value = "";
  replyError.value = "";
}

async function reply(id) {
  const content = draft.value.trim();
  if (!content || sending.value) return;
  sending.value = true;
  replyError.value = "";
  message.value = "";
  try {
    await feedbackApi.reply(id, content);
    replying.value = null;
    draft.value = "";
    message.value = "回复已发送。";
    refresh.value += 1;
  } catch (cause) {
    replyError.value = cause.message;
  } finally {
    sending.value = false;
  }
}
</script>

<template>
  <section class="feedback-module feedback-surface" aria-labelledby="lecture-feedback-heading">
    <h2 id="lecture-feedback-heading">反馈与统计</h2>
    <p v-if="message" role="status">{{ message }}</p>
    <p v-if="error" class="feedback-error" role="alert">
      {{ error }}
      <AppButton variant="secondary" @click="refresh += 1">重试</AppButton>
    </p>
    <p v-else-if="loading" role="status">正在加载讲座反馈…</p>
    <template v-if="stats">
      <dl class="feedback-metrics">
        <div><dt>应到</dt><dd>{{ stats.registrationBase }}</dd></div>
        <div><dt>签到</dt><dd>{{ stats.checkinCount }}</dd></div>
        <div><dt>缺席</dt><dd>{{ stats.absentCount }}</dd></div>
        <div><dt>到场率</dt><dd>{{ formatFeedbackRate(stats.attendanceRate) }}</dd></div>
        <div><dt>反馈率</dt><dd>{{ formatFeedbackRate(stats.feedbackRate) }}</dd></div>
        <div><dt>平均评分</dt><dd>{{ stats.avgRating ?? "暂无数据" }}</dd></div>
      </dl>
      <div v-if="stats.feedbackCount" class="feedback-distribution" aria-label="按星级统计反馈数">
        <div v-for="(count, index) in stats.ratingDistribution" :key="index">
          <span>{{ index + 1 }} 星</span>
          <meter :value="count" :max="stats.feedbackCount" :aria-label="`${index + 1} 星反馈数`" />
          <span>{{ count }}</span>
        </div>
      </div>
    </template>
    <form class="feedback-actions" @submit.prevent="filter">
      <label class="feedback-inline">
        <span>评分</span>
        <select v-model="filters.rating">
          <option value="">全部</option>
          <option v-for="rating in 5" :key="rating" :value="rating">{{ rating }} 分</option>
        </select>
      </label>
      <label class="feedback-inline">
        <span>回复状态</span>
        <select v-model="filters.hasReply">
          <option value="">全部</option>
          <option :value="false">待回复</option>
          <option :value="true">已回复</option>
        </select>
      </label>
      <AppButton type="submit" variant="secondary">筛选</AppButton>
    </form>
    <EmptyState v-if="!loading && !error && !data?.records.length" title="暂无符合条件的反馈" />
    <ul v-if="data?.records.length" class="feedback-list">
      <li v-for="item in data.records" :key="item.id">
        <h3>{{ item.studentName }} · {{ item.rating }} 分</h3>
        <p>{{ displayTime(item.createdAt) }}</p>
        <p class="feedback-content">{{ item.content }}</p>
        <p v-if="item.replied" class="feedback-content"><strong>已回复</strong> {{ item.replySummary }}</p>
        <AppButton
          v-else
          variant="secondary"
          :aria-expanded="replying === item.id"
          :disabled="sending"
          @click="editReply(item.id)"
        >{{ replying === item.id ? "收起回复" : "回复" }}</AppButton>
        <form v-if="replying === item.id" class="feedback-form feedback-detail" @submit.prevent="reply(item.id)">
          <label><span>回复内容</span><textarea v-model="draft" required maxlength="500" rows="3" :disabled="sending" /></label>
          <p v-if="replyError" class="feedback-error" role="alert">{{ replyError }}</p>
          <div><AppButton type="submit" :disabled="!draft.trim() || sending">{{ sending ? "发送中…" : "发送回复" }}</AppButton></div>
        </form>
      </li>
    </ul>
    <FeedbackPager v-if="data" :page="page" :size="PAGE_SIZE" :total="data.total" @page="page = $event" />
  </section>
</template>
