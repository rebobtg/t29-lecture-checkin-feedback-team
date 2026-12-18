import test from "node:test";
import assert from "node:assert/strict";
import {
  spotlightPosition,
  allowsEntrance,
} from "../src/motion/lectureMotion.js";

test("聚光中心使用容器内的坐标，越界时停在边缘", () => {
  const bounds = { left: 100, top: 200, width: 400, height: 160 };
  assert.deepEqual(spotlightPosition(220, 280, bounds), { x: 120, y: 80 });
  assert.deepEqual(spotlightPosition(560, 180, bounds), { x: 400, y: 0 });
});

test("开启减少动态效果时不执行入场动画", () => {
  assert.equal(allowsEntrance({ matches: true }), false);
  assert.equal(allowsEntrance({ matches: false }), true);
  assert.equal(allowsEntrance(undefined), false);
});

test("滚动揭示只触发一次，并在切换减少动画或卸载时释放观察器", async (t) => {
  const { vLectureEntrance } = await import("../src/motion/lectureMotion.js");
  let onEntries;
  let listener;
  let disconnected = 0;
  const observed = new Set();
  const preference = {
    matches: false,
    addEventListener(_, handler) {
      listener = handler;
    },
    removeEventListener() {
      listener = null;
    },
  };
  globalThis.window = {
    matchMedia: () => preference,
    IntersectionObserver: class {
      constructor(cb) {
        onEntries = cb;
      }
      observe(target) {
        observed.add(target);
      }
      unobserve(target) {
        observed.delete(target);
      }
      disconnect() {
        disconnected++;
        observed.clear();
      }
    },
  };
  t.after(() => {
    delete globalThis.window;
  });
  const classes = new Set();
  const element = {
    matches: () => false,
    classList: { add: (x) => classes.add(x), remove: (x) => classes.delete(x) },
  };
  vLectureEntrance.mounted(element, {});
  assert.ok(observed.has(element));
  onEntries([{ target: element, isIntersecting: false }]);
  assert.equal(classes.size, 0);
  onEntries([{ target: element, isIntersecting: true }]);
  assert.equal(observed.size, 0);
  assert.ok(classes.has("campus-reveal"));
  preference.matches = true;
  listener();
  assert.equal(classes.size, 0);
  assert.equal(listener, null);
  vLectureEntrance.beforeUnmount(element);
  vLectureEntrance.mounted(element, {});
  assert.equal(observed.size, 0);
  preference.matches = false;
  vLectureEntrance.mounted(element, {});
  vLectureEntrance.beforeUnmount(element);
  assert.equal(disconnected, 2);
});
