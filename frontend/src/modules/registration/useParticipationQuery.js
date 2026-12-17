import { ref, watch, onScopeDispose } from "vue";
import { createLatestRequest } from "../../state/latestRequest.js";

export function useParticipationQuery(sources, read) {
  const data = ref(null);
  const loading = ref(true);
  const error = ref("");
  const request = createLatestRequest();
  const reload = () =>
    request.run(read, {
      start() {
        data.value = null;
        error.value = "";
        loading.value = true;
      },
      success(value) {
        data.value = value;
      },
      error(cause) {
        error.value = cause.message;
      },
      finish() {
        loading.value = false;
      },
    });
  watch(sources, reload, { immediate: true });
  onScopeDispose(() => request.cancel());
  return { data, loading, error, reload };
}
