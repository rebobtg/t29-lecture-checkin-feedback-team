import FeedbackStatisticsPage from "./FeedbackStatisticsPage.vue";
import LectureFeedbackPanel from "./LectureFeedbackPanel.vue";
import StudentFeedbackLink from "./StudentFeedbackLink.vue";
import StudentFeedbackPage from "./StudentFeedbackPage.vue";
import "./feedback.css";

export const feedbackNavigation = [
  { key: "my-feedback", label: "我的反馈", roles: ["STUDENT"], component: StudentFeedbackPage },
  { key: "feedback-statistics", label: "讲座统计", roles: ["ORGANIZER", "ADMIN"], component: FeedbackStatisticsPage },
];

export const feedbackLecturePanels = [
  { key: "feedback-link", roles: ["STUDENT"], statuses: ["FEEDBACK_OPEN"], component: StudentFeedbackLink },
  { key: "feedback-management", roles: ["ORGANIZER", "ADMIN"], component: LectureFeedbackPanel },
];
