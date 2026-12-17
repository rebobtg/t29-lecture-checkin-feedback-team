import { ref, computed, watch, onMounted, onUnmounted } from "vue";
const fields = [
  "title",
  "summary",
  "speaker",
  "category",
  "coverKey",
  "venueId",
  "capacity",
  "registrationDeadline",
  "checkinOpenAt",
  "startAt",
  "endAt",
  "feedbackDeadline",
];
export function useEditorGuard({
  user,
  modal,
  editingId,
  form,
  venueForm,
  userForm,
  remark,
  busy,
  password,
  nav,
}) {
  const baseline = ref(""),
    discardPrompt = ref(false),
    recoverableDraft = ref(null),
    draftStatus = ref("");
  let resolveLeave, pending;
  const snapshot = () =>
    JSON.stringify(
      modal.value === "lecture"
        ? form
        : modal.value === "venue"
          ? venueForm
          : modal.value === "user"
            ? userForm
            : modal.value === "transition"
              ? remark.value
              : null,
    );
  const dirty = computed(() =>
    modal.value
      ? snapshot() !== baseline.value
      : nav.value === "profile" && Object.values(password).some(Boolean),
  );
  const key = () => `t29-lecture-draft:v1:${user.value?.id}`;
  const removeDraft = () => {
    try {
      sessionStorage.removeItem(key());
    } catch {}
    recoverableDraft.value = null;
    draftStatus.value = "";
  };
  watch(modal, () => {
    baseline.value = snapshot();
  });
  watch(
    form,
    () => {
      if (modal.value !== "lecture" || editingId.value || !dirty.value) return;
      try {
        sessionStorage.setItem(
          key(),
          JSON.stringify({
            savedAt: Date.now(),
            form: Object.fromEntries(fields.map((k) => [k, form[k]])),
          }),
        );
        draftStatus.value = "临时草稿已保存在当前浏览器标签页";
      } catch {
        draftStatus.value = "浏览器无法保存临时草稿，请保持页面打开";
      }
    },
    { deep: true, flush: "post" },
  );
  function findDraft() {
    draftStatus.value = "";
    recoverableDraft.value = null;
    if (editingId.value) return;
    try {
      const saved = JSON.parse(sessionStorage.getItem(key()));
      if (saved?.form && saved.savedAt > Date.now() - 7 * 86400000)
        recoverableDraft.value = saved;
      else if (saved) removeDraft();
    } catch {
      removeDraft();
    }
  }
  function restoreDraft() {
    if (!recoverableDraft.value) return;
    const saved = recoverableDraft.value.form;
    for (const field of fields)
      if (Object.hasOwn(saved, field)) form[field] = saved[field];
    recoverableDraft.value = null;
  }
  function stashAndClose() {
    if (modal.value !== "lecture" || editingId.value || busy.value) return;
    try {
      sessionStorage.setItem(
        key(),
        JSON.stringify({
          savedAt: Date.now(),
          form: Object.fromEntries(fields.map((k) => [k, form[k]])),
        }),
      );
      modal.value = null;
    } catch {
      draftStatus.value = "浏览器无法保存临时草稿，请保持页面打开";
    }
  }
  function askLeave() {
    if (busy.value && (modal.value || dirty.value))
      return Promise.resolve(false);
    if (!dirty.value) return Promise.resolve(true);
    if (pending) return pending;
    discardPrompt.value = true;
    pending = new Promise((resolve) => {
      resolveLeave = resolve;
    });
    return pending;
  }
  function settleLeave(discard) {
    if (discard) {
      if (modal.value === "lecture" && !editingId.value) removeDraft();
      Object.assign(password, {
        oldPassword: "",
        newPassword: "",
        confirm: "",
      });
      baseline.value = snapshot();
    }
    discardPrompt.value = false;
    resolveLeave?.(discard);
    pending = null;
    resolveLeave = null;
  }
  const beforeUnload = (e) => {
    if (dirty.value) {
      e.preventDefault();
      e.returnValue = "";
    }
  };
  onMounted(() => window.addEventListener("beforeunload", beforeUnload));
  onUnmounted(() => {
    window.removeEventListener("beforeunload", beforeUnload);
    resolveLeave?.(false);
  });
  return {
    dirty,
    discardPrompt,
    recoverableDraft,
    draftStatus,
    findDraft,
    restoreDraft,
    removeDraft,
    askLeave,
    settleLeave,
    stashAndClose,
  };
}
