<script setup>
import { useWorkspace } from "../state/workspace.js";
import { Mic2, ArrowRight, ShieldCheck, Eye, EyeOff } from "lucide-vue-next";
const { register, failure, signIn, auth, showPassword, busy } = useWorkspace();
</script>

<template>
  <div class="login-shell">
    <section class="login-story">
      <div class="brand">
        <strong>知会<span>LECTURE SPACE</span></strong>
      </div>
      <div class="story-copy">
        <h1>好的想法，<br />值得一次<span>相聚。</span></h1>
        <p>
          发现新的视角，也让你的声音被听见。<br />在知会，让每一次分享都有回响。
        </p>
      </div>
      <div class="story-bottom">
        <div class="story-caption">
          <Mic2 :size="20" /><span>下一场灵感，从这里开始</span>
        </div>
        <span>知会 / Lecture Space</span>
      </div>
    </section>
    <section class="login-panel">
      <div class="auth-box">
        <h2>{{ register ? "创建学生账号" : "欢迎回到知会" }}</h2>
        <p class="muted">
          {{
            register
              ? "注册后即可浏览校园讲座"
              : "一处入口，连接校园里的每一场精彩。"
          }}
        </p>
        <div class="auth-tabs">
          <button
            :class="{ active: !register }"
            @click="
              register = false;
              failure = '';
            "
          >
            账号登录</button
          ><button
            :class="{ active: register }"
            @click="
              register = true;
              failure = '';
            "
          >
            学生注册
          </button>
        </div>
        <form @submit.prevent="signIn">
          <label
            >用户名<input
              v-model="auth.username"
              required
              minlength="4"
              maxlength="24"
              autocomplete="username"
              placeholder="请输入用户名" /></label
          ><label v-if="register"
            >显示名称<input
              v-model="auth.displayName"
              required
              maxlength="40"
              placeholder="请输入模拟昵称" /></label
          ><label
            >密码
            <div class="password-input">
              <input
                v-model="auth.password"
                :type="showPassword ? 'text' : 'password'"
                required
                :minlength="register ? 8 : 1"
                maxlength="64"
                :autocomplete="register ? 'new-password' : 'current-password'"
                placeholder="请输入密码"
              /><button
                type="button"
                :aria-label="showPassword ? '隐藏密码' : '显示密码'"
                @click="showPassword = !showPassword"
              >
                <EyeOff v-if="showPassword" :size="18" /><Eye
                  v-else
                  :size="18"
                />
              </button></div
          ></label>
          <div v-if="failure" class="error" role="alert">{{ failure }}</div>
          <AppButton variant="primary" class="wide" :disabled="busy">
            {{ busy ? "正在处理…" : register ? "创建账号" : "登录工作台"
            }}<ArrowRight :size="17" />
          </AppButton>
        </form>
        <div class="auth-note">
          <ShieldCheck :size="18" /><span
            >仅用于课程演示，请使用模拟信息。<br />主办方与管理员账号由管理员分配。</span
          >
        </div>
      </div>
      <div class="login-bottom">知会 · 校园讲座签到与反馈平台</div>
    </section>
  </div>
</template>
