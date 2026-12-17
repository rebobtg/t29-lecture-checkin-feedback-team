// Sequence checks also protect against transports that ignore cancellation.
export function createLatestRequest() {
  let sequence = 0,
    controller;
  return {
    cancel() {
      sequence++;
      controller?.abort();
    },
    async run(task, { start, success, error, finish } = {}) {
      const id = ++sequence;
      controller?.abort();
      controller = new AbortController();
      const signal = controller.signal;
      start?.();
      try {
        const value = await task(signal);
        if (id === sequence && !signal.aborted) success?.(value);
      } catch (e) {
        if (id === sequence && e.name !== "AbortError") error?.(e);
      } finally {
        if (id === sequence) finish?.();
      }
    },
  };
}
