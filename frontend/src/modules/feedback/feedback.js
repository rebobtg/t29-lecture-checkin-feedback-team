import { api } from "../../api.js";

export function feedbackQuery(filters) {
  const params = new URLSearchParams();
  for (const [key, value] of Object.entries(filters)) {
    if (value != null && value !== "") params.set(key, value);
  }
  return params.size ? "?" + params : "";
}

export function formatFeedbackRate(rate) {
  return rate == null ? "暂无数据" : `${rate}%`;
}

function localDate(date) {
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${date.getFullYear()}-${month}-${day}`;
}

export function defaultTrendWindow(now = new Date()) {
  const start = new Date(now);
  start.setDate(start.getDate() - 29);
  return {
    startDate: localDate(start),
    endDate: localDate(now),
    granularity: "day",
  };
}

export function displayTime(value) {
  return value ? value.replace("T", " ").slice(0, 16) : "—";
}

export const feedbackApi = {
  mine: (filters, signal) =>
    api("/feedbacks/my" + feedbackQuery(filters), { signal }),
  pending: (signal) => api("/feedbacks/pending", { signal }),
  detail: (id, signal) => api(`/feedbacks/${id}`, { signal }),
  create: (body) => api("/feedbacks", { method: "POST", body }),
  forLecture: (id, filters, signal) =>
    api(`/lectures/${id}/feedbacks` + feedbackQuery(filters), { signal }),
  reply: (id, content) =>
    api(`/feedbacks/${id}/reply`, { method: "POST", body: { content } }),
  lectureStats: (id, signal) => api(`/statistics/lectures/${id}`, { signal }),
  overview: (signal) => api("/statistics/overview", { signal }),
  trend: (filters, signal) =>
    api("/statistics/trend" + feedbackQuery(filters), { signal }),
  organizerStats: (filters, signal) =>
    api("/statistics/my-lectures" + feedbackQuery(filters), { signal }),
};
