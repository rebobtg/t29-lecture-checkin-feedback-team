<script setup>
import { useWorkspace } from "../state/workspace";

const { saveVenue, venueForm, fieldError, closeModal, busy } = useWorkspace();
</script>
<template>
  <form @submit.prevent="saveVenue">
    <div class="modal-body">
      <label
        >场地名称<input
          v-model="venueForm.name"
          required
          maxlength="80" /></label
      ><label
        >位置<input v-model="venueForm.location" required maxlength="120"
      /></label>
      <div class="form-grid">
        <label
          >容量<input
            v-model.number="venueForm.capacity"
            type="number"
            min="1"
            max="3000"
            required /></label
        ><label
          >状态<select v-model.number="venueForm.enabled">
            <option :value="1">可用</option>
            <option :value="0">停用</option>
          </select></label
        >
      </div>
      <p class="hint">存在未结束讲座时，不能缩减容量或停用场地。</p>
      <div v-if="fieldError" class="error" role="alert">
        {{ fieldError }}
      </div>
    </div>
    <div class="modal-foot">
      <AppButton type="button" variant="secondary" @click="closeModal"
        >取消</AppButton
      ><AppButton variant="primary" :disabled="busy">保存场地</AppButton>
    </div>
  </form>
</template>
