<script setup>
import { computed } from "vue";
import { useWorkspace } from "../state/workspace.js";
import {
  PanelsTopLeft,
  List,
  CalendarDays,
  MapPin,
  Plus,
  Search,
  ArrowUpRight,
  ChevronLeft,
  ChevronRight,
  RefreshCw,
} from "lucide-vue-next";
import BroadcastArt from "../components/BroadcastArt.vue";
import { vLectureEntrance } from "../motion/lectureMotion.js";
import LecturePoster from "../LecturePoster.vue";
const {
  failure,
  todayCount,
  compact,
  setViewMode,
  changePage,
  filterToday,
  clearFilters,
  manager,
  openEditor,
  counts,
  spotlight,
  showSpotlight,
  statusNames,
  date,
  time,
  openLecture,
  admin,
  total,
  initialize,
  displayMode,
  query,
  filter,
  stages,
  search,
  categories,
  loading,
  lectures,
  month,
  day,
  loadLectures,
  pages,
} = useWorkspace();
const todayLabel = new Intl.DateTimeFormat("zh-CN", {
  timeZone: "Asia/Shanghai",
  month: "long",
  day: "numeric",
  weekday: "long",
}).format(new Date());
const activeFilters = computed(() =>
  [
    query.status && statusNames[query.status],
    query.category,
    query.keyword && `“${query.keyword}”`,
  ].filter(Boolean),
);
</script>

<template>
  <header
    class="page-heading lecture-heading neo-heading"
    :class="{ 'student-heading': !manager }"
  >
    <div>
      <h1>
        {{ manager ? "讲座工作台" : "校园讲座公告板" }}
      </h1>
      <p>
        {{
          manager
            ? "从发布、签到到反馈，跟进每一场讲座。"
            : "找一场感兴趣的讲座，记好时间，去现场听。"
        }}
      </p>
    </div>
    <BroadcastArt />
    <div class="heading-actions">
      <span class="today-label"
        ><CalendarDays :size="18" aria-hidden="true" />{{ todayLabel }}</span
      ><AppButton v-if="manager" variant="primary" @click="openEditor()">
        <Plus :size="18" />创建讲座
      </AppButton>
    </div>
  </header>

  <div v-if="manager" class="task-links" aria-label="讲座待办">
    <button @click="filterToday" :aria-pressed="!!query.onDate">
      <span>今天的讲座</span><strong>{{ todayCount }}</strong
      ><ArrowUpRight :size="15" />
    </button>
    <button @click="filter('DRAFT')" :aria-pressed="query.status === 'DRAFT'">
      <span>待发布</span><strong>{{ counts.DRAFT || 0 }}</strong
      ><ArrowUpRight :size="15" />
    </button>
    <button
      @click="filter('REG_OPEN')"
      :aria-pressed="query.status === 'REG_OPEN'"
    >
      <span>待开放签到</span><strong>{{ counts.REG_OPEN || 0 }}</strong
      ><ArrowUpRight :size="15" />
    </button>
    <button
      @click="filter('IN_PROGRESS')"
      :aria-pressed="query.status === 'IN_PROGRESS'"
    >
      <span>待结束授课</span><strong>{{ counts.IN_PROGRESS || 0 }}</strong
      ><ArrowUpRight :size="15" />
    </button>
  </div>
  <section
    v-if="!manager && spotlight && showSpotlight"
    :key="spotlight.id"
    class="feature-lecture"
    aria-label="精选讲座"
  >
    <div class="feature-copy">
      <div class="feature-meta">
        <strong class="neo-feature-label">精选讲座</strong>
        <StatusBadge :status="spotlight.status" />
        <span>{{ spotlight.category }}</span>
      </div>
      <h2>{{ spotlight.title }}</h2>
      <p class="feature-speaker">{{ spotlight.speaker }}</p>
      <p class="feature-schedule">
        <CalendarDays :size="17" aria-hidden="true" />
        <time :datetime="spotlight.startAt"
          >{{ date(spotlight.startAt) }} {{ time(spotlight.startAt) }}</time
        >
        <span>{{ spotlight.venueName }}</span>
      </p>
      <button class="feature-button" @click="openLecture(spotlight)">
        查看讲座<ArrowUpRight :size="18" aria-hidden="true" />
      </button>
    </div>
    <LecturePoster
      class="feature-scene"
      :category="spotlight.category"
      :title="spotlight.title"
      :cover-key="spotlight.coverKey"
      :priority="true"
    />
  </section>
  <section class="collection" :class="{ 'manager-collection': manager }">
    <div v-if="query.onDate" class="active-filter">
      {{ query.onDate }} 的讲座<button
        class="text-button"
        @click="clearFilters"
      >
        清除日期筛选
      </button>
    </div>
    <div class="section-head">
      <h2>
        {{ admin ? "全部讲座" : manager ? "我的讲座" : "讲座一览" }}
        <small>{{ total }} 场</small>
      </h2>
      <div class="collection-actions">
        <button
          v-if="manager"
          class="text-button density-toggle"
          @click="compact = !compact"
        >
          {{ compact ? "舒展显示" : "紧凑显示" }}
        </button>
        <button
          class="text-button"
          @click="
            loadLectures();
            initialize();
          "
        >
          <RefreshCw :size="15" />刷新
        </button>
        <div class="view-switch" aria-label="讲座视图">
          <button
            :class="{ active: displayMode === 'cards' }"
            :aria-pressed="displayMode === 'cards'"
            aria-label="卡片视图"
            @click="setViewMode('cards')"
          >
            <PanelsTopLeft :size="17" /></button
          ><button
            :class="{ active: displayMode === 'list' }"
            :aria-pressed="displayMode === 'list'"
            aria-label="列表视图"
            @click="setViewMode('list')"
          >
            <List :size="17" />
          </button>
        </div>
      </div>
    </div>
    <div class="filter-tabs">
      <button
        :class="{ active: !query.status }"
        :aria-pressed="!query.status"
        @click="filter('')"
      >
        全部</button
      ><button
        v-for="s in manager
          ? stages
          : [
              'REG_OPEN',
              'CHECKIN_OPEN',
              'IN_PROGRESS',
              'FEEDBACK_OPEN',
              'CLOSED',
            ]"
        :key="s"
        :class="{ active: query.status === s }"
        :aria-pressed="query.status === s"
        @click="filter(s)"
      >
        {{ statusNames[s]
        }}<small v-if="manager && showSpotlight">{{
          counts[s] || 0
        }}</small></button
      ><button
        v-if="manager"
        :class="{ active: query.status === 'CANCELLED' }"
        :aria-pressed="query.status === 'CANCELLED'"
        @click="filter('CANCELLED')"
      >
        已取消
      </button>
    </div>
    <label class="mobile-status"
      >讲座状态
      <select :value="query.status" @change="filter($event.target.value)">
        <option value="">全部状态</option>
        <option
          v-for="status in manager
            ? [...stages, 'CANCELLED']
            : stages.filter((s) => s !== 'DRAFT')"
          :key="status"
          :value="status"
        >
          {{ statusNames[status] }}
        </option>
      </select>
    </label>
    <form class="filter-bar" @submit.prevent="search">
      <div class="search-input">
        <Search :size="17" /><input
          v-model="query.keyword"
          maxlength="100"
          placeholder="搜索讲座标题或讲者"
          aria-label="搜索讲座"
        />
      </div>
      <select v-model="query.category" @change="search" aria-label="讲座分类">
        <option value="">全部分类</option>
        <option v-for="c in categories" :key="c">{{ c }}</option></select
      ><AppButton variant="secondary">查询</AppButton>
    </form>
    <div v-if="activeFilters.length" class="query-summary">
      <span>当前筛选：{{ activeFilters.join(" · ") }}</span
      ><button class="text-button" @click="clearFilters">清除筛选</button>
    </div>
    <div v-if="loading" class="collection-loading" role="status">
      <span class="loading-indicator" aria-hidden="true"></span>正在加载讲座…
    </div>
    <EmptyState
      v-else-if="failure && !lectures.length"
      title="暂时无法加载讲座"
      description="请根据上方提示检查后重试。"
      ><AppButton variant="secondary" @click="loadLectures"
        >重新加载</AppButton
      ></EmptyState
    >
    <EmptyState
      v-else-if="!lectures.length"
      title="暂时没有符合条件的讲座"
      :description="
        '试着调整筛选条件' + (manager ? '，或创建你的第一场讲座。' : '。')
      "
    >
      <AppButton variant="secondary" @click="clearFilters">清除筛选</AppButton>
    </EmptyState>
    <div
      v-else
      class="lecture-grid"
      :class="{
        'list-view': displayMode === 'list',
        compact: manager && compact,
      }"
    >
      <article
        v-for="(l, index) in lectures"
        :key="l.id"
        v-lecture-entrance
        class="lecture-card"
        :class="{ 'is-archived': ['CLOSED', 'CANCELLED'].includes(l.status) }"
      >
        <time
          v-if="displayMode === 'list'"
          class="lecture-date"
          :datetime="l.startAt"
          ><span>{{ month(l.startAt) }}月</span
          ><strong>{{ day(l.startAt) }}</strong></time
        >
        <button
          class="cover"
          @click="openLecture(l)"
          :aria-label="'查看' + l.title"
        >
          <LecturePoster
            :category="l.category"
            :title="l.title"
            :cover-key="l.coverKey"
            :priority="index < 2"
          />
        </button>
        <div class="card-body">
          <div class="card-topline">
            <span class="category">{{ l.category }}</span
            ><StatusBadge :status="l.status" />
          </div>
          <button class="card-title" @click="openLecture(l)">
            {{ l.title }}
          </button>
          <p class="speaker">
            {{ l.speaker }} <span>· {{ l.organizerName }}</span>
          </p>
          <div class="card-meta">
            <time :datetime="l.startAt"
              ><CalendarDays :size="15" aria-hidden="true" />{{
                displayMode === "list"
                  ? time(l.startAt) + " 开始"
                  : date(l.startAt) + " " + time(l.startAt)
              }}</time
            ><span
              ><MapPin :size="15" aria-hidden="true" />{{ l.venueName }}</span
            >
          </div>
          <div class="card-footer">
            <span>限 {{ l.capacity }} 人</span
            ><button @click="openLecture(l)">
              {{ manager ? "管理讲座" : "查看详情" }}<ArrowUpRight :size="15" />
            </button>
          </div>
        </div>
      </article>
    </div>
    <div class="pagination">
      <span>共 {{ total }} 场 · 每页 {{ query.size }} 场</span>
      <div>
        <button
          aria-label="上一页"
          :disabled="query.page <= 1"
          @click="changePage(query.page - 1)"
        >
          <ChevronLeft :size="17" /></button
        ><span>{{ query.page }} / {{ pages }}</span
        ><button
          aria-label="下一页"
          :disabled="query.page >= pages"
          @click="changePage(query.page + 1)"
        >
          <ChevronRight :size="17" />
        </button>
      </div>
    </div>
  </section>
</template>
