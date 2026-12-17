import { api } from "../../api.js";

export const participationStates = {
  REGISTERED: "已报名",
  CHECKED_IN: "已签到",
  ATTENDED: "已到场",
  NO_SHOW: "缺席",
  CANCELLED: "已取消",
};

export const actionLabels = {
  register: "报名参加",
  reregister: "重新报名",
  cancel: "取消报名",
  checkin: "立即签到",
};

export const recordActions = {
  REGISTER: "报名",
  RE_REGISTER: "重新报名",
  CANCEL: "学生取消报名",
  CHECK_IN: "签到",
  ATTEND: "确认到场",
  NO_SHOW: "登记缺席",
  LECTURE_CANCEL: "讲座取消",
};

function beijingTime(value) {
  if (!value) return NaN;
  return Date.parse(
    /(?:Z|[+-]\d\d:\d\d)$/.test(value) ? value : value + "+08:00",
  );
}

export function studentAction(lecture, registration, now) {
  if (
    lecture.status === "REG_OPEN" &&
    now < beijingTime(lecture.registrationDeadline)
  ) {
    if (!registration) return "register";
    if (registration.status === "CANCELLED") return "reregister";
    if (registration.status === "REGISTERED") return "cancel";
  }
  if (
    registration?.status === "REGISTERED" &&
    lecture.status === "CHECKIN_OPEN" &&
    now >= beijingTime(lecture.checkinOpenAt) &&
    now < beijingTime(lecture.startAt)
  ) {
    return "checkin";
  }
  return null;
}

export function submitParticipation(action, lectureId, registrationId) {
  let path;
  switch (action) {
    case "register":
    case "reregister":
      path = `/lectures/${lectureId}/registrations`;
      break;
    case "checkin":
      path = `/lectures/${lectureId}/checkins`;
      break;
    case "cancel":
      path = `/registrations/my/${registrationId}/cancel`;
      break;
    default:
      throw new Error("未知的参与操作");
  }
  return api(path, { method: "POST" });
}
