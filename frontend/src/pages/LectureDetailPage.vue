<script setup>
import { ref, watch } from "vue";
import { useWorkspace } from "../state/workspace.js";
import LecturePoster from "../LecturePoster.vue";
import { vLectureEntrance } from "../motion/lectureMotion.js";
import {
  CalendarDays,
  MapPin,
  Users,
  ArrowRight,
  Clock,
  ChevronLeft,
  ShieldCheck,
  Link,
  Check,
} from "lucide-vue-next";

const {
  navigate,
  detailLoading,
  availability,
  roles,
  allowedPanels,
  user,
  openLecture,
  selected,
  statusNames,
  month,
  day,
  datetime,
  manager,
  stages,
  logs,
  openEditor,
  nextAction,
  askTransition,
  actionLabels,
} = useWorkspace();

const copyState = ref("idle");
const copyMessage = ref("");
watch(
  () => selected.value?.id,
  () => {
    copyState.value = "idle";
    copyMessage.value = "";
  },
);

async function copyLectureLink() {
  const lectureId = selected.value?.id;
  copyState.value = "copying";
  copyMessage.value = "";
  try {
    if (!navigator.clipboard?.writeText)
      throw new Error("clipboard unavailable");
    await navigator.clipboard.writeText(window.location.href);
    if (selected.value?.id !== lectureId) return;
    copyState.value = "copied";
    copyMessage.value = "讲座链接已复制。访问时仍需登录并具有相应权限。";
  } catch {
    if (selected.value?.id !== lectureId) return;
    copyState.value = "error";
    copyMessage.value = "未能复制链接，请直接复制浏览器地址栏中的地址。";
  }
}
</script>

<template>
  <div v-if="detailLoading" class="detail-loading" role="status">
    <CalendarDays :size="24" aria-hidden="true" />
    <p>正在加载讲座…</p>
  </div>
  <article
    v-else-if="selected"
    class="lecture-detail"
    :class="{ 'manager-detail': manager }"
  >
    <nav class="detail-toolbar" aria-label="讲座详情导航">
      <button class="detail-back" @click="navigate('lectures')">
        <ChevronLeft :size="17" aria-hidden="true" />返回讲座列表
      </button>
      <button
        class="detail-copy"
        :disabled="copyState === 'copying'"
        @click="copyLectureLink"
      >
        <Check v-if="copyState === 'copied'" :size="16" aria-hidden="true" />
        <Link v-else :size="16" aria-hidden="true" />
        {{
          copyState === "copied"
            ? "已复制链接"
            : copyState === "copying"
              ? "正在复制…"
              : "复制链接"
        }}
      </button>
    </nav>
    <p
      v-if="copyMessage"
      class="detail-copy-feedback"
      :class="{ 'is-error': copyState === 'error' }"
      role="status"
    >
      {{ copyMessage }}
    </p>

    <header
      :key="selected.id"
      v-lecture-entrance="'.detail-title-column > *'"
      class="detail-editorial-hero"
    >
      <div class="detail-title-column">
        <h1>{{ selected.title }}</h1>
        <div class="detail-labels">
          <span class="detail-topic">{{ selected.category }}</span>
          <StatusBadge :status="selected.status" />
        </div>
        <dl class="detail-byline">
          <div>
            <dt>主讲</dt>
            <dd>{{ selected.speaker }}</dd>
          </div>
          <div>
            <dt>主办</dt>
            <dd>{{ selected.organizerName }}</dd>
          </div>
        </dl>
        <div class="detail-opening">
          <div class="detail-calendar" aria-hidden="true">
            <span>{{ month(selected.startAt) }}月</span>
            <strong>{{ day(selected.startAt) }}</strong>
          </div>
          <div class="detail-opening-info">
            <time :datetime="selected.startAt">{{
              datetime(selected.startAt)
            }}</time>
            <span
              ><MapPin :size="15" aria-hidden="true" />{{
                selected.venueName
              }}</span
            >
          </div>
        </div>
      </div>
      <figure class="detail-cover">
        <LecturePoster
          :category="selected.category"
          :title="selected.title"
          :cover-key="selected.coverKey"
          :priority="true"
        />
        <figcaption>
          主题配图<span>{{ selected.category }}</span>
        </figcaption>
      </figure>
    </header>

    <div class="detail-content-grid" :class="{ 'has-management': manager }">
      <div class="detail-reading-column">
        <section
          class="detail-section detail-introduction"
          aria-labelledby="detail-intro-title"
        >
          <h2 id="detail-intro-title">关于这场讲座</h2>
          <p class="detail-summary">{{ selected.summary }}</p>
        </section>

        <section
          class="detail-section"
          aria-labelledby="detail-arrangement-title"
        >
          <div class="detail-section-heading">
            <h2 id="detail-arrangement-title">活动安排</h2>
            <span>以下时间均为北京时间</span>
          </div>
          <dl class="detail-facts">
            <div>
              <dt><MapPin :size="17" aria-hidden="true" />活动场地</dt>
              <dd>
                {{ selected.venueName
                }}<small>{{ selected.venueLocation }}</small>
              </dd>
            </div>
            <div>
              <dt><Users :size="17" aria-hidden="true" />参与名额</dt>
              <dd>
                {{ selected.capacity }} 人<small>以报名时的可用名额为准</small>
              </dd>
            </div>
            <div>
              <dt><Clock :size="17" aria-hidden="true" />授课时间</dt>
              <dd>
                <time :datetime="selected.startAt">{{
                  datetime(selected.startAt)
                }}</time
                ><small>至 {{ datetime(selected.endAt) }}</small>
              </dd>
            </div>
            <div>
              <dt><CalendarDays :size="17" aria-hidden="true" />报名截止</dt>
              <dd>
                <time :datetime="selected.registrationDeadline">{{
                  datetime(selected.registrationDeadline)
                }}</time
                ><small>签到开放 {{ datetime(selected.checkinOpenAt) }}</small>
              </dd>
            </div>
          </dl>
        </section>

        <section
          v-if="manager"
          class="detail-section"
          aria-labelledby="detail-progress-title"
        >
          <div class="detail-section-heading">
            <h2 id="detail-progress-title">讲座进程</h2>
            <span v-if="selected.status === 'CANCELLED'"
              >讲座已取消，进程已停止</span
            >
          </div>
          <ol class="detail-stages" aria-label="讲座业务阶段">
            <li
              v-for="(stage, i) in stages"
              :key="stage"
              :class="{
                'is-done': stages.indexOf(selected.status) > i,
                'is-current': selected.status === stage,
              }"
              :aria-current="selected.status === stage ? 'step' : undefined"
            >
              <span class="detail-stage-marker" aria-hidden="true">
                <Check v-if="stages.indexOf(selected.status) > i" :size="14" />
                <template v-else>{{ i + 1 }}</template>
              </span>
              <span>{{ statusNames[stage] }}</span>
            </li>
          </ol>
          <p class="detail-deadline">
            <Clock :size="15" aria-hidden="true" />反馈截止：{{
              datetime(selected.feedbackDeadline)
            }}
          </p>
        </section>

        <section
          v-if="manager"
          class="detail-section"
          aria-labelledby="detail-history-title"
        >
          <div class="detail-section-heading">
            <h2 id="detail-history-title">状态流转记录</h2>
            <span>{{ logs.length }} 条记录</span>
          </div>
          <ol v-if="logs.length" class="detail-log-list">
            <li v-for="log in logs" :key="log.id" class="detail-log-entry">
              <time :datetime="log.createdAt">{{
                datetime(log.createdAt)
              }}</time>
              <div class="detail-log-content">
                <h3>
                  <span>{{ statusNames[log.fromStatus] || "创建" }}</span>
                  <ArrowRight :size="14" aria-hidden="true" />
                  <span class="sr-only">转为</span>
                  <span>{{ statusNames[log.toStatus] || log.toStatus }}</span>
                </h3>
                <p v-if="log.remark" class="detail-log-remark">
                  {{ log.remark }}
                </p>
                <p class="detail-log-actor">
                  {{ log.actorName || "用户"
                  }}<span
                    >{{ roles[log.actorRole] || "未知角色" }} · #{{
                      log.actorId
                    }}</span
                  >
                </p>
              </div>
            </li>
          </ol>
          <p v-else class="detail-history-empty">
            暂无流转记录。讲座状态发生变化后，操作记录会显示在这里。
          </p>
        </section>
      </div>

      <aside
        v-if="manager"
        class="detail-management"
        aria-labelledby="detail-management-title"
      >
        <div class="detail-management-heading">
          <h2 id="detail-management-title">管理操作</h2>
          <ShieldCheck :size="21" aria-hidden="true" />
        </div>
        <div class="detail-management-status">
          <span>当前状态</span><StatusBadge :status="selected.status" />
        </div>
        <div class="detail-management-actions">
          <AppButton
            v-if="selected.status === 'DRAFT'"
            variant="secondary"
            class="wide"
            @click="openEditor(selected)"
            >编辑草稿</AppButton
          >
          <AppButton
            v-if="nextAction[selected.status]"
            variant="primary"
            class="wide"
            :disabled="!availability.enabled"
            :aria-describedby="
              !availability.enabled ? 'action-availability' : undefined
            "
            @click="askTransition(nextAction[selected.status])"
          >
            {{ actionLabels[nextAction[selected.status]]
            }}<ArrowRight :size="16" aria-hidden="true" />
          </AppButton>
        </div>
        <p
          v-if="nextAction[selected.status] && !availability.enabled"
          id="action-availability"
          class="detail-availability"
        >
          <Clock :size="16" aria-hidden="true" /><span
            >{{ availability.reason }}（北京时间）</span
          >
        </p>
        <p
          v-if="['CLOSED', 'CANCELLED'].includes(selected.status)"
          class="detail-archived"
        >
          此讲座已归档，不能继续修改状态。
        </p>
        <button
          v-if="['DRAFT', 'REG_OPEN', 'CHECKIN_OPEN'].includes(selected.status)"
          class="detail-cancel"
          @click="askTransition('CANCEL')"
        >
          取消讲座
        </button>
        <p class="detail-management-tip">
          操作记录会同步保存。<br />请确认活动安排后继续。
        </p>
      </aside>
    </div>

    <section
      v-for="panel in allowedPanels.filter(
        (item) => !item.statuses || item.statuses.includes(selected.status),
      )"
      :key="panel.key"
      class="panel detail-extension"
      :data-panel="panel.key"
      v-lecture-entrance
    >
      <component
        :is="panel.component"
        :lecture="selected"
        :user="user"
        v-on="
          panel.refreshLectureOnChange
            ? { changed: () => openLecture(selected) }
            : {}
        "
      />
    </section>
  </article>
  <div v-else class="detail-unavailable">
    <CalendarDays :size="30" aria-hidden="true" />
    <h1>暂时无法显示这场讲座</h1>
    <p>请确认链接和访问权限，或返回列表查看其他讲座。</p>
    <button class="secondary" @click="navigate('lectures')">
      <ChevronLeft :size="16" aria-hidden="true" />返回讲座列表
    </button>
  </div>
</template>
