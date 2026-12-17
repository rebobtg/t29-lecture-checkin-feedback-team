import test from "node:test";
import assert from "node:assert/strict";
import { createLatestRequest } from "../src/state/latestRequest.js";
import { normalizeQuery, actionAvailability } from "../src/domain/lecture.js";
import { api } from "../src/http.js";
const deferred = () => {
  let resolve, reject;
  const promise = new Promise((a, b) => {
    resolve = a;
    reject = b;
  });
  return { promise, resolve, reject };
};
test("late draft response cannot replace the latest closed filter even if transport ignores abort", async () => {
  const channel = createLatestRequest(),
    old = deferred(),
    recent = deferred();
  let selected,
    finishes = 0,
    oldSignal;
  const a = channel.run(
    (signal) => {
      oldSignal = signal;
      return old.promise;
    },
    { success: (v) => (selected = v), finish: () => finishes++ },
  );
  const b = channel.run(() => recent.promise, {
    success: (v) => (selected = v),
    finish: () => finishes++,
  });
  assert.equal(oldSignal.aborted, true);
  recent.resolve("CLOSED");
  await b;
  old.resolve("DRAFT");
  await a;
  assert.equal(selected, "CLOSED");
  assert.equal(finishes, 1);
});
test("stale error and logout cancellation cannot update UI", async () => {
  const channel = createLatestRequest(),
    old = deferred();
  let changes = 0;
  const a = channel.run(() => old.promise, {
    success: () => changes++,
    error: () => changes++,
    finish: () => changes++,
  });
  channel.cancel();
  old.reject(new Error("old request"));
  await a;
  assert.equal(changes, 0);
});
test("latest failure still reports and releases loading", async () => {
  let result = [];
  await createLatestRequest().run(() => Promise.reject(new Error("offline")), {
    error: (e) => result.push(e.message),
    finish: () => result.push("done"),
  });
  assert.deepEqual(result, ["offline", "done"]);
});
test("query parser rejects unsupported status, array inputs, and invalid page", () => {
  assert.deepEqual(
    normalizeQuery({ status: "ADMIN", page: "-8", keyword: ["bad"] }),
    { keyword: "", status: "", category: "", page: 1, size: 12, onDate: "" },
  );
  assert.equal(
    normalizeQuery({ page: "2", status: "CLOSED", onDate: "2026-11-20" }).page,
    2,
  );
});
test("check-in hint honors both edges in Beijing time", () => {
  const l = {
    status: "REG_OPEN",
    checkinOpenAt: "2026-11-20T13:30:00",
    startAt: "2026-11-20T14:00:00",
  };
  assert.equal(
    actionAvailability(l, Date.parse("2026-11-20T05:29:59Z")).enabled,
    false,
  );
  assert.match(
    actionAvailability(l, Date.parse("2026-11-20T05:29:59Z")).reason,
    /13:30/,
  );
  assert.equal(
    actionAvailability(l, Date.parse("2026-11-20T05:30:00Z")).enabled,
    true,
  );
  assert.equal(
    actionAvailability(l, Date.parse("2026-11-20T06:00:00Z")).enabled,
    false,
  );
});
test("start, finish, close and expired draft respect backend time windows", () => {
  const now = Date.parse("2026-11-20T06:00:00Z");
  assert.equal(
    actionAvailability(
      { status: "DRAFT", registrationDeadline: "2026-11-20T14:00:00" },
      now,
    ).enabled,
    false,
  );
  assert.equal(
    actionAvailability(
      {
        status: "CHECKIN_OPEN",
        startAt: "2026-11-20T14:00:00",
        endAt: "2026-11-20T16:00:00",
      },
      now,
    ).enabled,
    true,
  );
  assert.equal(
    actionAvailability(
      { status: "IN_PROGRESS", endAt: "2026-11-20T16:00:00" },
      now,
    ).enabled,
    false,
  );
  assert.equal(
    actionAvailability(
      { status: "FEEDBACK_OPEN", feedbackDeadline: "2026-11-21T16:00:00" },
      now,
    ).enabled,
    false,
  );
});
test("request timeout, cancellation, cleanup and 401 handling", async (t) => {
  const savedFetch = globalThis.fetch;
  let expired = 0;
  globalThis.sessionStorage = { getItem: () => null, removeItem: () => {} };
  globalThis.window = { dispatchEvent: () => expired++ };
  t.after(() => {
    globalThis.fetch = savedFetch;
    delete globalThis.sessionStorage;
    delete globalThis.window;
  });
  globalThis.fetch = (_url, { signal }) =>
    new Promise((_, reject) => {
      const abort = () => reject(new DOMException("aborted", "AbortError"));
      if (signal.aborted) abort();
      else signal.addEventListener("abort", abort, { once: true });
    });
  await assert.rejects(api("/lectures", { timeoutMs: 10 }), /加载超时/);
  await assert.rejects(
    api("/lectures", { method: "POST", body: {}, timeoutMs: 10 }),
    /刷新确认操作结果/,
  );
  const cancel = new AbortController();
  const pending = api("/lectures", { signal: cancel.signal });
  cancel.abort();
  await assert.rejects(pending, { name: "AbortError" });
  globalThis.fetch = async () => ({
    ok: false,
    status: 401,
    json: async () => ({ code: 401, message: "expired" }),
  });
  await assert.rejects(api("/lectures"), /expired/);
  assert.equal(expired, 1);
  await assert.rejects(api("/auth/login", { method: "POST" }), /expired/);
  assert.equal(expired, 1);
});
