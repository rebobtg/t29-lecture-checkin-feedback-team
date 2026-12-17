<script setup>
import { useWorkspace } from "../state/workspace";
import CoverPicker from "./CoverPicker.vue";
const {
  stashAndClose,
  editingId,
  saveLecture,
  form,
  categories,
  venues,
  fieldError,
  closeModal,
  busy,
  recoverableDraft,
  restoreDraft,
  removeDraft,
  draftStatus,
} = useWorkspace();
</script>
<template>
  <form @submit.prevent="saveLecture">
    <div class="modal-body">
      <div v-if="recoverableDraft" class="draft-recovery">
        <p>有一份尚未提交的临时草稿。</p>
        <button type="button" class="text-button" @click="restoreDraft">
          恢复草稿</button
        ><button type="button" class="text-button" @click="removeDraft">
          清除草稿
        </button>
      </div>
      <p v-if="draftStatus" class="draft-status" role="status">
        {{ draftStatus }}
      </p>
      <fieldset class="form-section">
        <legend>讲座内容</legend>
        <label
          >讲座标题<input
            v-model="form.title"
            required
            maxlength="100"
            placeholder="一个清晰的标题，让好内容被看见"
        /></label>
        <div class="form-grid">
          <label
            >讲者<input
              v-model="form.speaker"
              required
              maxlength="60"
              placeholder="模拟讲者名称"
          /></label>
          <label
            >讲座分类<select v-model="form.category">
              <option v-for="c in categories">{{ c }}</option>
            </select></label
          >
        </div>
        <label
          >讲座介绍<textarea
            v-model="form.summary"
            required
            maxlength="2000"
            rows="3"
            placeholder="介绍分享内容、适合人群和参与收获…"
          ></textarea>
        </label>
        <CoverPicker
          v-model="form.coverKey"
          :title="form.title"
          :category="form.category"
        />
      </fieldset>
      <fieldset class="form-section">
        <legend>场地与人数</legend>
        <div class="form-grid">
          <label
            >活动场地<select v-model.number="form.venueId" required>
              <option
                v-for="v in venues.filter((v) => v.enabled)"
                :value="v.id"
              >
                {{ v.name }} · {{ v.capacity }} 人
              </option>
            </select></label
          >
          <label
            >报名上限<input
              v-model.number="form.capacity"
              type="number"
              min="1"
              max="3000"
              required
          /></label>
        </div>
      </fieldset>
      <fieldset class="form-section">
        <legend>时间安排</legend>
        <div class="form-grid">
          <label
            >报名截止<input
              v-model="form.registrationDeadline"
              type="datetime-local"
              step="1"
              required
          /></label>
          <label
            >签到开始<input
              v-model="form.checkinOpenAt"
              type="datetime-local"
              step="1"
              required
          /></label>
          <label
            >授课开始<input
              v-model="form.startAt"
              type="datetime-local"
              step="1"
              required
          /></label>
          <label
            >授课结束<input
              v-model="form.endAt"
              type="datetime-local"
              step="1"
              required
          /></label>
        </div>
        <label
          >反馈截止<input
            v-model="form.feedbackDeadline"
            type="datetime-local"
            step="1"
            required
        /></label>
        <p class="hint">
          请按顺序安排日程：报名截止 → 签到开始 → 授课开始 → 授课结束 →
          反馈截止。
        </p>
      </fieldset>
      <div v-if="fieldError" class="error" role="alert">
        {{ fieldError }}
      </div>
    </div>
    <div class="modal-foot">
      <span>保存后为草稿，确认无误后再发布</span
      ><button
        v-if="!editingId"
        type="button"
        class="text-button"
        :disabled="busy"
        @click="stashAndClose"
      >
        暂存关闭</button
      ><AppButton type="button" variant="secondary" @click="closeModal"
        >取消</AppButton
      ><AppButton variant="primary" :disabled="busy">
        {{ busy ? "保存中…" : "保存草稿" }}
      </AppButton>
    </div>
  </form>
</template>
