<script setup>
import { vLectureEntrance } from "../motion/lectureMotion.js";
import { nextTick, ref } from "vue";
import { useWorkspace } from "../state/workspace.js";
import {
  ArrowDown,
  ArrowRight,
  CalendarDays,
  Eye,
  EyeOff,
  MapPin,
  MessageSquareText,
  Mic2,
  ShieldCheck,
} from "lucide-vue-next";
const { register, failure, signIn, auth, showPassword, busy } = useWorkspace();
const usernameInput = ref(null);

async function focusLogin() {
  register.value = false;
  failure.value = "";
  await nextTick();
  usernameInput.value?.focus();
}
</script>

<template>
  <div class="neo-home">
    <header class="neo-masthead">
      <div class="neo-frame neo-masthead-inner">
        <div class="neo-wordmark">
          <span class="neo-mark"><Mic2 :size="23" aria-hidden="true" /></span>
          <strong>知会</strong>
          <span class="neo-brand-detail">校园讲座平台</span>
        </div>
        <nav aria-label="首页导航">
          <button type="button" class="neo-key" @click="focusLogin">
            账号登录 <ArrowDown :size="15" aria-hidden="true" />
          </button>
        </nav>
      </div>
    </header>
    <main class="neo-frame neo-home-main">
      <div class="neo-hero">
        <section class="neo-poster" aria-labelledby="home-heading">
          <div class="neo-poster-copy">
            <h1 id="home-heading">去现场，<br />听点新的。</h1>
            <p>从报名到反馈，在知会参加一场校园讲座。</p>
          </div>
          <svg class="neo-poster-art" viewBox="0 0 360 348" aria-hidden="true">
            <defs>
              <pattern
                id="poster-lines"
                width="10"
                height="10"
                patternUnits="userSpaceOnUse"
                patternTransform="rotate(45)"
              >
                <path d="M0 0v10" stroke="#000" stroke-width="3" />
              </pattern>
              <pattern
                id="poster-dots"
                width="12"
                height="12"
                patternUnits="userSpaceOnUse"
              >
                <circle cx="3" cy="3" r="1.55" />
              </pattern>
              <pattern
                id="poster-grain"
                width="31"
                height="29"
                patternUnits="userSpaceOnUse"
              >
                <path d="M3 7h1m11 4h1m8 12h1M6 23h1m19-20h1" stroke="#000" />
              </pattern>
            </defs>
            <path d="M217 20h127v98H217z" fill="url(#poster-dots)" />
            <path d="M21 293h145v39H21z" fill="url(#poster-lines)" />
            <path
              d="M72 28h231v275H72z"
              fill="#000"
              transform="rotate(9 183 165)"
            />
            <g transform="rotate(9 183 165)">
              <path
                d="M64 20h231v275H64z"
                fill="#FFE135"
                stroke="#000"
                stroke-width="4"
              />
              <path
                d="M73 29h213v255H73z"
                fill="url(#poster-grain)"
                opacity=".25"
              />
              <circle
                cx="179"
                cy="145"
                r="82"
                fill="#FFF9B0"
                stroke="#000"
                stroke-width="3"
              />
              <circle
                cx="179"
                cy="145"
                r="63"
                fill="none"
                stroke="#000"
                stroke-width="2"
                stroke-dasharray="2 6"
              />
              <path d="M64 250h231" stroke="#000" stroke-width="4" />
              <path d="M226 265h50m-50 12h32" stroke="#000" stroke-width="3" />
              <path d="M78 265h25v15H78z" fill="url(#poster-lines)" />
            </g>
            <g
              transform="rotate(29 177 165)"
              stroke="#000"
              stroke-width="4"
              stroke-linejoin="round"
            >
              <path
                d="M158 158h38l-8 112h-22z"
                fill="#000"
                transform="translate(5 6)"
              />
              <path d="M158 158h38l-8 112h-22z" fill="#00BFFF" />
              <path d="M168 200h18m-15 12h12" />
              <rect
                x="137"
                y="69"
                width="79"
                height="106"
                rx="39"
                fill="#FF1493"
              />
              <path d="M137 109h79m-77 14h75m-71 14h67m-59 14h51" />
            </g>
            <path
              d="M292 58l7 23 24 7-24 7-7 23-7-23-23-7 23-7z"
              fill="#00BFFF"
              stroke="#000"
              stroke-width="3"
            />
            <path
              d="M46 183l5 15 15 5-15 5-5 15-5-15-15-5 15-5z"
              fill="#FF1493"
              stroke="#000"
              stroke-width="3"
            />
          </svg>
        </section>
        <section class="neo-auth" aria-labelledby="auth-heading">
          <div class="auth-box">
            <h2 id="auth-heading">
              {{ register ? "创建学生账号" : "登录知会" }}
            </h2>
            <div class="auth-tabs">
              <button
                :class="{ active: !register }"
                :aria-pressed="!register"
                @click="
                  register = false;
                  failure = '';
                "
              >
                账号登录</button
              ><button
                :class="{ active: register }"
                :aria-pressed="register"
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
                  ref="usernameInput"
                  v-model="auth.username"
                  required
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
                    :maxlength="register ? 64 : undefined"
                    :autocomplete="
                      register ? 'new-password' : 'current-password'
                    "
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
                {{ busy ? "正在处理…" : register ? "创建账号" : "登录知会"
                }}<ArrowRight :size="17" />
              </AppButton>
            </form>
            <div class="auth-note">
              <ShieldCheck :size="18" /><span
                >仅用于课程演示，请使用模拟信息。<br />主办方与管理员账号由管理员分配。</span
              >
            </div>
          </div>
        </section>
      </div>
      <ol
        v-lecture-entrance="'li'"
        class="neo-flow"
        aria-label="参加讲座的步骤"
      >
        <li>
          <span class="neo-step-icon"
            ><CalendarDays :size="23" aria-hidden="true"
          /></span>
          <div>
            <strong>发现与报名</strong>
            <p>按分类、时间和状态找到感兴趣的讲座。</p>
          </div>
        </li>
        <li>
          <span class="neo-step-icon"
            ><MapPin :size="23" aria-hidden="true"
          /></span>
          <div>
            <strong>按时签到</strong>
            <p>看好场地，在签到开放期间完成签到。</p>
          </div>
        </li>
        <li>
          <span class="neo-step-icon"
            ><MessageSquareText :size="23" aria-hidden="true"
          /></span>
          <div>
            <strong>留下反馈</strong>
            <p>讲座结束后，和主办方分享你的感受。</p>
          </div>
        </li>
      </ol>
    </main>
    <footer class="neo-home-footer">
      <div class="neo-frame">
        <strong>知会</strong>
        <span>校园讲座签到与反馈平台</span>
      </div>
    </footer>
  </div>
</template>
