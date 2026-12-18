import MyRegistrations from "./modules/registration/MyRegistrations.vue";
import StudentParticipation from "./modules/registration/StudentParticipation.vue";
import ParticipationRoster from "./modules/registration/ParticipationRoster.vue";
import { feedbackLecturePanels, feedbackNavigation } from "./modules/feedback/index.js";

export const extensionNavigation = [
  { key: "my-registrations", label: "我的活动", roles: ["STUDENT"], component: MyRegistrations },
  ...feedbackNavigation,
];
export const extensionLecturePanels = [
  {
    key: "student-participation",
    roles: ["STUDENT"],
    component: StudentParticipation,
    refreshLectureOnChange: true,
  },
  { key: "participation-roster", roles: ["ORGANIZER", "ADMIN"], component: ParticipationRoster },
  ...feedbackLecturePanels,
];
