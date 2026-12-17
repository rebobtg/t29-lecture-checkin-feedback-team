import test from "node:test";
import assert from "node:assert/strict";
import {
  formatFeedbackRate,
  feedbackQuery,
  defaultTrendWindow,
} from "../src/modules/feedback/feedback.js";

test("零比例可见、缺少统计值单独提示", () => {
  assert.equal(formatFeedbackRate(0), "0%");
  assert.equal(formatFeedbackRate(null), "暂无数据");
  assert.equal(formatFeedbackRate(66.7), "66.7%");
});

test("筛选保留未回复值并编码搜索关键字", () => {
  assert.equal(
    feedbackQuery({ hasReply: false, rating: "", lectureTitle: "C++ / Java" }),
    "?hasReply=false&lectureTitle=C%2B%2B+%2F+Java",
  );
  assert.equal(feedbackQuery({ rating: null }), "");
});

test("趋势默认取本地日期向前 29 天，包含当天", () => {
  assert.deepEqual(defaultTrendWindow(new Date(2026, 11, 1, 0, 15)), {
    startDate: "2026-11-02",
    endDate: "2026-12-01",
    granularity: "day",
  });
});
