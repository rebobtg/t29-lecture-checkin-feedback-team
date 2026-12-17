<script setup>
import { ref, onMounted, onUnmounted, nextTick, useId } from "vue";
import { X } from "lucide-vue-next";
defineProps({ title: String, large: Boolean, disabled: Boolean });
const emit = defineEmits(["close"]);
const panel = ref(null),
  titleId = useId();
let trigger;
function keys(e) {
  if (e.key === "Escape") {
    e.preventDefault();
    e.stopPropagation();
    emit("close");
    return;
  }
  if (e.key !== "Tab") return;
  const list = [
    ...panel.value.querySelectorAll(
      "button:not(:disabled),input:not(:disabled),select:not(:disabled),textarea:not(:disabled),a[href]",
    ),
  ].filter((el) => el.getClientRects().length);
  const first = list[0],
    last = list.at(-1);
  if (e.shiftKey && document.activeElement === first) {
    e.preventDefault();
    last?.focus();
  } else if (!e.shiftKey && document.activeElement === last) {
    e.preventDefault();
    first?.focus();
  }
}
onMounted(async () => {
  trigger = document.activeElement;
  await nextTick();
  panel.value?.querySelector("button")?.focus();
});
onUnmounted(async () => {
  await nextTick();
  if (trigger?.isConnected) trigger.focus();
});
</script>
<template>
  <div class="modal-backdrop" @click.self="!disabled && emit('close')">
    <section
      ref="panel"
      class="modal"
      :class="{ large }"
      role="dialog"
      aria-modal="true"
      :aria-labelledby="titleId"
      @keydown="keys"
    >
      <header class="modal-head">
        <h2 :id="titleId">{{ title }}</h2>
        <button
          class="icon-button"
          :disabled="disabled"
          aria-label="关闭窗口"
          @click="emit('close')"
        >
          <X :size="20" />
        </button>
      </header>
      <slot />
    </section>
  </div>
</template>
