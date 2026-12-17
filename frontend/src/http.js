export async function api(path, options = {}) {
  const { signal, timeoutMs = 15000, ...request } = options;
  const controller = new AbortController();
  let timedOut = false;
  const cancel = () => controller.abort();
  if (signal?.aborted) cancel();
  else signal?.addEventListener("abort", cancel, { once: true });
  const timer = setTimeout(() => {
    timedOut = true;
    controller.abort();
  }, timeoutMs);
  try {
    const token = sessionStorage.getItem("t29-token");
    const response = await fetch(
      (import.meta.env?.VITE_API_BASE || "") + "/api" + path,
      {
        ...request,
        signal: controller.signal,
        headers: {
          "Content-Type": "application/json",
          ...(token ? { Authorization: "Bearer " + token } : {}),
          ...request.headers,
        },
        body:
          request.body === undefined ? undefined : JSON.stringify(request.body),
      },
    );
    const result = await response.json();
    if (controller.signal.aborted)
      throw new DOMException("Request cancelled", "AbortError");
    if (!response.ok || result.code !== 0) {
      if (response.status === 401 && path !== "/auth/login") {
        sessionStorage.removeItem("t29-token");
        window.dispatchEvent(new Event("session-expired"));
      }
      const error = new Error(result.message || "请求失败，请稍后重试");
      error.status = response.status;
      throw error;
    }
    return result.data;
  } catch (error) {
    if (timedOut)
      throw new Error(
        request.method && request.method !== "GET"
          ? "请求超时，请刷新确认操作结果后再重试"
          : "加载超时，请检查网络后重试",
      );
    if (signal?.aborted || error.name === "AbortError")
      throw new DOMException("Request cancelled", "AbortError");
    if (error instanceof TypeError)
      throw new Error("网络连接失败，请检查网络后重试");
    if (error instanceof SyntaxError)
      throw new Error("服务响应异常，请稍后重试");
    throw error;
  } finally {
    clearTimeout(timer);
    signal?.removeEventListener("abort", cancel);
  }
}
