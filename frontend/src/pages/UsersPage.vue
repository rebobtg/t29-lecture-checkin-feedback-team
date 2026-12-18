<script setup>
import { useWorkspace } from "../state/workspace.js";
import {
  Search,
  ChevronLeft,
  ChevronRight,
  ShieldCheck,
} from "lucide-vue-next";
const {
  loading,
  failure,
  searchUsers,
  userPage,
  loadUsers,
  userKeyword,
  users,
  roles,
  user,
  editUser,
  userTotal,
} = useWorkspace();
</script>

<template>
  <div class="page-heading neo-heading">
    <div>
      <h1>用户与权限</h1>
      <p>管理模拟账号的角色与访问权限。</p>
    </div>
    <div class="secure-pill"><ShieldCheck :size="18" />权限变更即时生效</div>
  </div>
  <section class="panel">
    <form class="filter-bar" @submit.prevent="searchUsers()">
      <div class="search-input">
        <Search :size="17" /><input
          v-model="userKeyword"
          placeholder="搜索用户名或显示名称"
          aria-label="搜索用户"
        />
      </div>
      <AppButton variant="secondary">查询</AppButton>
    </form>
    <div v-if="loading" class="empty" role="status">正在加载用户…</div>
    <EmptyState
      v-else-if="!users.length"
      :title="failure ? '暂时无法加载用户' : '没有找到符合条件的用户'"
      description="可调整搜索内容，或重新查询。"
    />
    <div v-else class="table-scroll">
      <table class="record-table">
        <thead>
          <tr>
            <th scope="col">用户</th>
            <th scope="col">用户名</th>
            <th scope="col">角色</th>
            <th scope="col">账号状态</th>
            <th scope="col">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="u in users">
            <td data-label="用户">
              <div class="table-title">
                <span class="avatar small">{{ u.displayName.slice(-2) }}</span
                >{{ u.displayName }}
              </div>
            </td>
            <td data-label="用户名">{{ u.username }}</td>
            <td data-label="角色">{{ roles[u.role] }}</td>
            <td data-label="账号状态">
              <span
                class="badge"
                :class="u.enabled ? 'REG_OPEN' : 'CANCELLED'"
                >{{ u.enabled ? "正常" : "已停用" }}</span
              >
            </td>
            <td data-label="操作">
              <span v-if="u.id === user.id" class="muted">当前账号</span
              ><button v-else class="text-button" @click="editUser(u)">
                管理权限
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div class="pagination">
      <span>共 {{ userTotal }} 个用户</span>
      <div>
        <button
          :disabled="userPage <= 1"
          @click="searchUsers(userPage - 1)"
          aria-label="上一页"
        >
          <ChevronLeft :size="17" /></button
        ><span>{{ userPage }}</span
        ><button
          :disabled="userPage * 10 >= userTotal"
          @click="searchUsers(userPage + 1)"
          aria-label="下一页"
        >
          <ChevronRight :size="17" />
        </button>
      </div>
    </div>
  </section>
</template>
