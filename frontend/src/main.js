import { createApp } from "vue";
import App from "./App.vue";
import "./style.css";
import { router } from "./router";
import AppButton from "./components/AppButton.vue";
import StatusBadge from "./components/StatusBadge.vue";
import EmptyState from "./components/EmptyState.vue";
createApp(App)
  .use(router)
  .component("AppButton", AppButton)
  .component("StatusBadge", StatusBadge)
  .component("EmptyState", EmptyState)
  .mount("#app");
