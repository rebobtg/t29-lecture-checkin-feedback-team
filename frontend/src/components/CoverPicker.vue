<script setup>
import { computed } from "vue";
import { covers, pickCover } from "../domain/covers";
const props = defineProps({ title: String, category: String });
const autoPreview = computed(
  () => pickCover("auto", props.category, props.title).src,
);
const model = defineModel({ default: "auto" });
</script>
<template>
  <fieldset class="cover-picker">
    <legend>讲座封面</legend>
    <p>自动匹配会按标题和分类选择真实摄影或原创校园插画；手动选择则固定使用该图。</p>
    <div class="cover-options">
      <label class="cover-option"
        ><input
          type="radio"
          value="auto"
          v-model="model"
          name="lecture-cover"
        /><img
          :src="autoPreview"
          alt=""
          width="96"
          height="64"
          loading="lazy"
        /><span class="cover-auto">自动匹配</span></label
      ><label v-for="cover in covers" :key="cover.key" class="cover-option"
        ><input
          type="radio"
          :value="cover.key"
          v-model="model"
          name="lecture-cover"
        /><img
          :src="cover.src"
          alt=""
          width="96"
          height="64"
          loading="lazy"
        /><span>{{ cover.label }}</span></label
      >
    </div>
  </fieldset>
</template>
