<script setup>
import { useWorkspace } from "../state/workspace";

const { saveUser, userForm, roles, fieldError, closeModal, busy } =
  useWorkspace();
</script>
<template>
  <form @submit.prevent="saveUser">
    <div class="modal-body">
      <p>
        管理账号：<b>{{ userForm.displayName }}</b>
      </p>
      <label
        >系统角色<select v-model="userForm.role">
          <option v-for="(label, key) in roles" :value="key">
            {{ label }}
          </option>
        </select></label
      ><label
        >账号状态<select v-model.number="userForm.enabled">
          <option :value="1">正常</option>
          <option :value="0">停用</option>
        </select></label
      >
      <p class="hint">保存后，该用户需要重新登录，新的权限将立即生效。</p>
      <div class="error" role="alert">
        {{ fieldError }}
      </div>
    </div>
    <div class="modal-foot">
      <AppButton type="button" variant="secondary" @click="closeModal"
        >取消</AppButton
      ><AppButton variant="primary" :disabled="busy">确认修改</AppButton>
    </div>
  </form>
</template>
