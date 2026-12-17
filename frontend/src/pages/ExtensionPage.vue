<script setup>
import { useWorkspace } from "../state/workspace";
const { currentExtension, user } = useWorkspace();
</script>
<template>
  <component
    v-if="currentExtension"
    :is="currentExtension.component"
    :user="user"
  />
  <EmptyState
    v-else
    title="该模块尚未开放"
    description="请确认接入配置及当前账号的访问权限。"
  />
</template>
