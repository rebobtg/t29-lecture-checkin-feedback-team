export const lectureStatuses = [
  "DRAFT",
  "REG_OPEN",
  "CHECKIN_OPEN",
  "IN_PROGRESS",
  "FEEDBACK_OPEN",
  "CLOSED",
  "CANCELLED",
];
export const lectureCategories = [
  "科技前沿",
  "人文艺术",
  "职业成长",
  "学术研究",
];
export function normalizeQuery(raw = {}) {
  const text = (k) => (typeof raw[k] === "string" ? raw[k] : "");
  const page = Number(text("page"));
  const onDate = text("onDate");
  return {
    keyword: text("keyword").slice(0, 100),
    status: lectureStatuses.includes(text("status")) ? text("status") : "",
    category: lectureCategories.includes(text("category"))
      ? text("category")
      : "",
    page: Number.isSafeInteger(page) && page > 0 && page <= 100000 ? page : 1,
    size: 12,
    onDate:
      /^\d{4}-\d{2}-\d{2}$/.test(onDate) && !Number.isNaN(Date.parse(onDate))
        ? onDate
        : "",
  };
}
export const queryParams = (q) =>
  Object.fromEntries(
    Object.entries(q).filter(
      ([k, v]) => v !== "" && k !== "size" && !(k === "page" && v === 1),
    ),
  );
export const localDate = () =>
  new Intl.DateTimeFormat("en-CA", {
    timeZone: "Asia/Shanghai",
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
  }).format(new Date());
export function actionAvailability(l, now = Date.now()) {
  if (!l) return { enabled: false, reason: "" };
  const stamp = (s) =>
    Date.parse(s && /(?:Z|[+-]\d\d:\d\d)$/.test(s) ? s : s + "+08:00");
  const at = (s) => s?.replace("T", " ").slice(5, 16);
  const window = (begin, end, label) =>
    now < stamp(begin)
      ? { enabled: false, reason: `${at(begin)} 可${label}` }
      : end && now >= stamp(end)
        ? { enabled: false, reason: `${label}时段已过，请核对活动安排` }
        : { enabled: true, reason: "" };
  switch (l.status) {
    case "DRAFT":
      return now >= stamp(l.registrationDeadline)
        ? { enabled: false, reason: "报名截止时间已过，请先编辑草稿" }
        : { enabled: true, reason: "" };
    case "REG_OPEN":
      return window(l.checkinOpenAt, l.startAt, "开放签到");
    case "CHECKIN_OPEN":
      return window(l.startAt, l.endAt, "开始讲座");
    case "IN_PROGRESS":
      return window(l.endAt, null, "开放反馈");
    case "FEEDBACK_OPEN":
      return window(l.feedbackDeadline, null, "结束讲座");
    default:
      return { enabled: false, reason: "讲座已归档" };
  }
}
