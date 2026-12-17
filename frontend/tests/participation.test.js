import test from "node:test";
import assert from "node:assert/strict";
import {
  studentAction,
  submitParticipation,
} from "../src/modules/registration/participation.js";

const lecture = {
  id: 12,
  status: "REG_OPEN",
  registrationDeadline: "2026-12-10T09:00:00",
  checkinOpenAt: "2026-12-10T09:30:00",
  startAt: "2026-12-10T10:00:00",
};
const registered = { id: 81, status: "REGISTERED" };

test("截止前可报名、复用已取消报名或取消本人有效报名，截止时停止", () => {
  const before = Date.parse("2026-12-10T00:59:59Z");
  assert.equal(studentAction(lecture, null, before), "register");
  assert.equal(
    studentAction(lecture, { status: "CANCELLED" }, before),
    "reregister",
  );
  assert.equal(studentAction(lecture, registered, before), "cancel");
  assert.equal(studentAction(lecture, { status: "CHECKED_IN" }, before), null);
  for (const entry of [null, registered, { status: "CANCELLED" }]) {
    assert.equal(studentAction(lecture, entry, before + 1000), null);
    assert.equal(
      studentAction({ ...lecture, status: "CANCELLED" }, entry, before),
      null,
    );
  }
});

test("只向已报名学生在北京时间签到窗口内显示签到", () => {
  const open = { ...lecture, status: "CHECKIN_OPEN" };
  const start = Date.parse("2026-12-10T01:30:00Z");
  assert.equal(studentAction(open, registered, start - 1), null);
  assert.equal(studentAction(open, registered, start), "checkin");
  assert.equal(
    studentAction(open, registered, Date.parse("2026-12-10T02:00:00Z")),
    null,
  );
  for (const entry of [
    null,
    { status: "CANCELLED" },
    { status: "CHECKED_IN" },
  ]) {
    assert.equal(studentAction(open, entry, start), null);
  }
});

test("取消走本人报名编号，重新报名和签到走讲座编号", async () => {
  const previous = [globalThis.fetch, globalThis.sessionStorage];
  const calls = [];
  try {
    globalThis.sessionStorage = { getItem: () => null };
    globalThis.fetch = async (url, options) => {
      calls.push([url, options.method]);
      return Response.json({ code: 0, data: { id: 81 } });
    };
    for (const action of ["register", "cancel", "reregister", "checkin"]) {
      assert.deepEqual(await submitParticipation(action, 12, 81), { id: 81 });
    }
    assert.deepEqual(calls, [
      ["/api/lectures/12/registrations", "POST"],
      ["/api/registrations/my/81/cancel", "POST"],
      ["/api/lectures/12/registrations", "POST"],
      ["/api/lectures/12/checkins", "POST"],
    ]);
  } finally {
    [globalThis.fetch, globalThis.sessionStorage] = previous;
  }
});
