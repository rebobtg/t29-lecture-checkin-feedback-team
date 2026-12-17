<script setup>
import { useWorkspace } from "../state/workspace.js";
import { Plus } from "lucide-vue-next";
const { editVenue, venues } = useWorkspace();
</script>

<template>
  <div class="page-heading">
    <div>
      <h1>场地管理</h1>
      <p>维护场地信息与容量，为讲座发布提供可靠依据。</p>
    </div>
    <AppButton variant="primary" @click="editVenue()">
      <Plus :size="18" />新增场地
    </AppButton>
  </div>
  <section class="panel">
    <h2>
      场地目录 <small>{{ venues.length }} 个</small>
    </h2>
    <div class="table-scroll">
      <table>
        <thead>
          <tr>
            <th>场地名称</th>
            <th>位置</th>
            <th>容量</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="v in venues">
            <td>
              <div class="table-title">
                {{ v.name }}
              </div>
            </td>
            <td>{{ v.location }}</td>
            <td>{{ v.capacity }} 人</td>
            <td>
              <span
                class="badge"
                :class="v.enabled ? 'REG_OPEN' : 'CANCELLED'"
                >{{ v.enabled ? "可用" : "停用" }}</span
              >
            </td>
            <td>
              <button class="text-button" @click="editVenue(v)">编辑</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
