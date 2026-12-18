<script setup>
import { useWorkspace } from "../state/workspace.js";
import { LockKeyhole } from "lucide-vue-next";
const { user, roles, changePassword, password, busy } = useWorkspace();
</script>

<template>
  <header class="page-heading neo-heading">
    <div>
      <h1>账号设置</h1>
      <p>查看账号资料与修改登录密码。</p>
    </div>
  </header>
  <div class="profile-grid">
    <section class="panel" aria-label="账号资料">
      <div class="profile-card">
        <div class="avatar large">{{ user.displayName.slice(-2) }}</div>
        <h2>{{ user.displayName }}</h2>
        <span class="badge REG_OPEN">{{ roles[user.role] }}</span>
      </div>
      <dl>
        <dt>用户名</dt>
        <dd>{{ user.username }}</dd>
        <dt>账号编号</dt>
        <dd>#{{ user.id }}</dd>
        <dt>账号状态</dt>
        <dd>正常</dd>
      </dl>
    </section>
    <section class="panel" aria-labelledby="password-heading">
      <h2 id="password-heading">修改登录密码</h2>
      <p class="muted">修改成功后，所有旧登录凭证失效，需要重新登录。</p>
      <form @submit.prevent="changePassword">
        <label
          >原密码<input
            v-model="password.oldPassword"
            type="password"
            autocomplete="current-password"
            required
            maxlength="64" /></label
        ><label
          >新密码<input
            v-model="password.newPassword"
            type="password"
            autocomplete="new-password"
            required
            minlength="8"
            maxlength="64"
            placeholder="8—64 个字符" /></label
        ><label
          >确认新密码<input
            v-model="password.confirm"
            type="password"
            autocomplete="new-password"
            required
            minlength="8"
            maxlength="64" /></label
        ><AppButton variant="primary" :disabled="busy">
          <LockKeyhole :size="16" />修改密码
        </AppButton>
      </form>
    </section>
  </div>
</template>
