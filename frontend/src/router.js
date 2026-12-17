import { createRouter, createWebHashHistory } from "vue-router";
import LectureListPage from "./pages/LectureListPage.vue";
import LectureDetailPage from "./pages/LectureDetailPage.vue";
import VenuesPage from "./pages/VenuesPage.vue";
import UsersPage from "./pages/UsersPage.vue";
import AccountPage from "./pages/AccountPage.vue";
import ExtensionPage from "./pages/ExtensionPage.vue";
import NotFoundPage from "./pages/NotFoundPage.vue";
export const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: "/", redirect: "/lectures" },
    { path: "/lectures", name: "lectures", component: LectureListPage },
    {
      path: "/lectures/:id(\\d+)",
      name: "lecture",
      component: LectureDetailPage,
    },
    {
      path: "/venues",
      name: "venues",
      component: VenuesPage,
      meta: { roles: ["ADMIN"] },
    },
    {
      path: "/users",
      name: "users",
      component: UsersPage,
      meta: { roles: ["ADMIN"] },
    },
    { path: "/account", name: "profile", component: AccountPage },
    { path: "/modules/:key", name: "extension", component: ExtensionPage },
    { path: "/:pathMatch(.*)*", name: "not-found", component: NotFoundPage },
  ],
  scrollBehavior(to, from, saved) {
    return saved || (to.path === from.path ? false : { top: 0 });
  },
});
