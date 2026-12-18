<script setup>
import { provide } from "vue";
import { useRouter, RouterView } from "vue-router";
import { createWorkspace, workspaceKey } from "./state/workspace.js";
import LoginPage from "./pages/LoginPage.vue";
import AppDialogs from "./components/AppDialogs.vue";
import {
  Mic2,
  LayoutDashboard,
  MapPin,
  Users,
  LogOut,
  ArrowUpRight,
  ChevronRight,
  X,
  Settings,
  FileText,
  Menu,
  AlertCircle,
  CheckCircle2,
} from "lucide-vue-next";
const workspace = createWorkspace(useRouter());
provide(workspaceKey, workspace);
const {
  discardPrompt,
  ready,
  user,
  modal,
  mobile,
  trapFocus,
  roles,
  nav,
  navigate,
  manager,
  admin,
  allowedExtensions,
  docsUrl,
  pageTitle,
  logout,
  failure,
  notice,
} = workspace;
</script>
<template>
  <div v-if="!ready" class="boot">正在打开讲座工作台…</div>
  <LoginPage v-else-if="!user" />
  <div
    v-else
    class="app-shell neo-workspace"
    :class="{ 'neo-board': $route.name === 'lectures' }"
    :inert="!!modal || discardPrompt"
  >
    <div v-if="mobile" class="mobile-backdrop" @click="mobile = false"></div>
    <aside
      id="workspace-nav"
      class="sidebar"
      :class="{ expanded: mobile }"
      @keydown="mobile && trapFocus($event)"
    >
      <button
        v-if="mobile"
        class="mobile-nav-close icon-button"
        aria-label="关闭导航"
        @click="mobile = false"
      >
        <X :size="20" />
      </button>
      <div class="brand">
        <span class="neo-mark">
          <Mic2 :size="21" aria-hidden="true" />
        </span>
        <strong>知会<span>校园讲座</span></strong>
      </div>
      <div class="space-label">{{ roles[user.role] }}工作区</div>
      <nav aria-label="主导航">
        <button
          :class="{ active: nav === 'lectures' }"
          :aria-current="nav === 'lectures' ? 'page' : undefined"
          @click="navigate('lectures')"
        >
          <Mic2 :size="19" />{{ manager ? "讲座管理" : "发现讲座" }}</button
        ><button
          v-if="admin"
          :class="{ active: nav === 'venues' }"
          :aria-current="nav === 'venues' ? 'page' : undefined"
          @click="navigate('venues')"
        >
          <MapPin :size="19" />场地管理</button
        ><button
          v-if="admin"
          :class="{ active: nav === 'users' }"
          :aria-current="nav === 'users' ? 'page' : undefined"
          @click="navigate('users')"
        >
          <Users :size="19" />用户管理</button
        ><button
          v-for="e in allowedExtensions"
          :key="e.key"
          :class="{ active: nav === e.key }"
          :aria-current="nav === e.key ? 'page' : undefined"
          @click="navigate(e.key)"
        >
          <LayoutDashboard :size="18" />{{ e.label }}
        </button>
        <div class="nav-divider"></div>
        <button
          :class="{ active: nav === 'profile' }"
          :aria-current="nav === 'profile' ? 'page' : undefined"
          @click="navigate('profile')"
        >
          <Settings :size="19" />账号设置</button
        ><a v-if="manager" :href="docsUrl" target="_blank" rel="noopener"
          ><FileText :size="19" />接口文档<ArrowUpRight :size="14"
        /></a>
      </nav>
      <button class="user-mini" @click="navigate('profile')">
        <div class="avatar">{{ user.displayName.slice(-2) }}</div>
        <span
          ><b>{{ user.displayName }}</b
          ><small>{{ roles[user.role] }}</small></span
        ><Settings :size="16" />
      </button>
    </aside>
    <div class="workspace" :inert="mobile">
      <header class="topbar">
        <div class="breadcrumb">
          <button
            class="mobile-menu icon-button"
            aria-label="展开导航"
            :aria-expanded="mobile"
            aria-controls="workspace-nav"
            @click="mobile = true"
          >
            <Menu /></button
          ><span>知会</span><ChevronRight :size="14" /><b>{{ pageTitle }}</b>
        </div>
        <div class="top-actions">
          <span class="demo-label">教学演示环境</span
          ><button
            class="icon-button"
            @click="logout"
            title="退出登录"
            aria-label="退出登录"
          >
            <LogOut :size="18" />
          </button>
        </div>
      </header>
      <main :class="'page-' + nav">
        <div v-if="failure" class="error global-error" role="alert">
          <AlertCircle :size="18" />{{ failure
          }}<button @click="failure = ''" aria-label="关闭提示">
            <X :size="16" />
          </button>
        </div>
        <RouterView />

        <footer class="workspace-footer">
          <span>知会 · 讲座签到与反馈平台</span><span>教学模拟数据</span>
        </footer>
      </main>
    </div>
  </div>
  <AppDialogs />
  <div v-if="notice" class="toast" role="status">
    <CheckCircle2 :size="18" />{{ notice }}
  </div>
</template>
