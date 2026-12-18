<script setup>
import { computed, ref, watch } from "vue";
import { useRoute } from "vue-router";
import AppButton from "../../components/AppButton.vue";
import EmptyState from "../../components/EmptyState.vue";
import FeedbackPager from "./FeedbackPager.vue";
import { displayTime, feedbackApi } from "./feedback.js";

const route = useRoute();
const PAGE_SIZE = 10;
const page = ref(1);
const keyword = ref("");
const submittedKeyword = ref("");
const refresh = ref(0);
const pending = ref([]);
const records = ref([]);
const total = ref(0);
const selected = ref("");
const rating = ref(5);
const content = ref("");
const editing = ref(false);
const loading = ref(true);
const saving = ref(false);
const error = ref("");
const actionError = ref("");
const notice = ref("");
const detailId = ref(null);
const detail = ref(null);
const detailError = ref("");
const canSubmit = computed(
  () => selected.value && content.value.trim() && !saving.value,
);

watch(
  [page, submittedKeyword, refresh],
  async (_, __, onCleanup) => {
    const controller = new AbortController();
    onCleanup(() => controller.abort());
    loading.value = true;
    error.value = "";
    try {
      const [items, data] = await Promise.all([
        feedbackApi.pending(controller.signal),
        feedbackApi.mine(
          {
            pageNum: page.value,
            pageSize: PAGE_SIZE,
            lectureTitle: submittedKeyword.value,
          },
          controller.signal,
        ),
      ]);
      pending.value = items;
      records.value = data.records;
      total.value = data.total;
      const requested = Number(route.query.lecture);
      if (
        !selected.value &&
        items.some((item) => item.lectureId === requested)
      ) {
        selected.value = requested;
        editing.value = true;
      }
    } catch (cause) {
      if (!controller.signal.aborted) error.value = cause.message;
    } finally {
      if (!controller.signal.aborted) loading.value = false;
    }
  },
  { immediate: true },
);

watch(detailId, async (id, _, onCleanup) => {
  detail.value = null;
  detailError.value = "";
  if (!id) return;
  const controller = new AbortController();
  onCleanup(() => controller.abort());
  try {
    detail.value = await feedbackApi.detail(id, controller.signal);
  } catch (cause) {
    if (!controller.signal.aborted) detailError.value = cause.message;
  }
});

function filter() {
  page.value = 1;
  submittedKeyword.value = keyword.value.trim();
}

async function submit() {
  if (!canSubmit.value) return;
  saving.value = true;
  actionError.value = "";
  notice.value = "";
  try {
    await feedbackApi.create({
      lectureId: Number(selected.value),
      rating: Number(rating.value),
      content: content.value.trim(),
    });
    selected.value = "";
    content.value = "";
    rating.value = 5;
    editing.value = false;
    notice.value = "反馈已提交。";
    page.value = 1;
    keyword.value = "";
    submittedKeyword.value = "";
    refresh.value += 1;
  } catch (cause) {
    actionError.value = cause.message;
  } finally {
    saving.value = false;
  }
}
</script>

<template>
  <div class="feedback-module">
    <header class="feedback-heading neo-heading">
      <div>
        <h1>我的反馈</h1>
        <p>查看已提交的评价与主办方回复。</p>
      </div>
      <AppButton v-if="pending.length && !editing" @click="editing = true"
        >填写反馈</AppButton
      >
    </header>
    <p v-if="notice" role="status">{{ notice }}</p>
    <p v-if="error" class="feedback-error" role="alert">
      {{ error }}
      <AppButton variant="secondary" @click="refresh += 1">重试</AppButton>
    </p>
    <p v-else-if="loading" role="status">正在加载反馈…</p>
    <section
      v-if="editing"
      class="feedback-surface"
      aria-labelledby="feedback-composer-title"
    >
      <h2 id="feedback-composer-title">填写反馈</h2>
      <form class="feedback-form" @submit.prevent="submit">
        <label>
          <span>讲座</span>
          <select v-model="selected" required :disabled="saving">
            <option value="" disabled>选择一场待评价讲座</option>
            <option
              v-for="item in pending"
              :key="item.lectureId"
              :value="item.lectureId"
            >
              {{ item.lectureTitle }}
            </option>
          </select>
        </label>
        <label>
          <span>评分</span>
          <select v-model="rating" required :disabled="saving">
            <option v-for="score in 5" :key="score" :value="score">
              {{ score }} 分
            </option>
          </select>
        </label>
        <label>
          <span>反馈内容</span>
          <textarea
            v-model="content"
            maxlength="500"
            rows="4"
            required
            :disabled="saving"
          />
        </label>
        <p v-if="actionError" class="feedback-error" role="alert">
          {{ actionError }}
        </p>
        <div class="feedback-actions">
          <AppButton type="submit" :disabled="!canSubmit">{{
            saving ? "提交中…" : "提交反馈"
          }}</AppButton>
          <AppButton
            type="button"
            variant="secondary"
            :disabled="saving"
            @click="editing = false"
            >收起</AppButton
          >
        </div>
      </form>
    </section>
    <section class="feedback-surface" aria-labelledby="feedback-history-title">
      <h2 id="feedback-history-title">反馈记录</h2>
      <form class="feedback-actions" @submit.prevent="filter">
        <label class="feedback-inline">
          <span>讲座标题</span>
          <input v-model="keyword" maxlength="100" />
        </label>
        <AppButton type="submit" variant="secondary">搜索</AppButton>
      </form>
      <EmptyState
        v-if="!loading && !error && !records.length"
        title="暂无反馈记录"
      />
      <ul v-if="records.length" class="feedback-list">
        <li v-for="item in records" :key="item.id">
          <h3>{{ item.lectureTitle }}</h3>
          <p>
            {{ item.rating }} 分 · {{ displayTime(item.createdAt) }} ·
            {{ item.replied ? "已回复" : "待回复" }}
          </p>
          <p class="feedback-content">{{ item.content }}</p>
          <AppButton
            variant="secondary"
            :aria-expanded="detailId === item.id"
            @click="detailId = detailId === item.id ? null : item.id"
            >{{ detailId === item.id ? "收起详情" : "查看详情" }}</AppButton
          >
          <div v-if="detailId === item.id" class="feedback-detail">
            <p v-if="detailError" class="feedback-error" role="alert">
              {{ detailError }}
            </p>
            <template v-else-if="detail">
              <p>
                {{ detail.venueName }} ·
                {{ displayTime(detail.lectureStartTime) }}
              </p>
              <p v-if="detail.replyContent" class="feedback-content">
                <strong>{{ detail.replierName || "主办方" }}的回复</strong
                ><br />
                {{ detail.replyContent }}
              </p>
              <p v-else>主办方尚未回复。</p>
            </template>
            <p v-else role="status">正在加载详情…</p>
          </div>
        </li>
      </ul>
      <FeedbackPager
        :page="page"
        :size="PAGE_SIZE"
        :total="total"
        @page="page = $event"
      />
    </section>
  </div>
</template>
