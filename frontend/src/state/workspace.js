import { createLatestRequest } from "./latestRequest.js";
import { useEditorGuard } from "./editorGuard.js";
import {
  normalizeQuery,
  queryParams,
  localDate,
  actionAvailability,
} from "../domain/lecture.js";
import {
  ref,
  reactive,
  computed,
  onMounted,
  onUnmounted,
  watch,
  nextTick,
} from "vue";
import { api } from "../api";
import { extensionNavigation, extensionLecturePanels } from "../extensions";
import { inject } from "vue";
export const workspaceKey = Symbol("workspace");
export function useWorkspace() {
  return inject(workspaceKey);
}
export function createWorkspace(router) {
  const docsUrl =
    import.meta.env.VITE_DOCS_URL || "http://localhost:8080/doc.html";

  const allowedExtensions = computed(() =>
    extensionNavigation.filter((x) => x.roles.includes(user.value?.role)),
  );
  const allowedPanels = computed(() =>
    extensionLecturePanels.filter((x) => x.roles.includes(user.value?.role)),
  );
  const currentExtension = computed(() =>
    allowedExtensions.value.find((x) => x.key === nav.value),
  );
  const user = ref(null),
    ready = ref(false),
    nav = ref("lectures"),
    notice = ref(""),
    failure = ref(""),
    busy = ref(false),
    loading = ref(false),
    mobile = ref(false);
  let toastTimer;
  function toast(s) {
    notice.value = s;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => (notice.value = ""), 4200);
  }
  const auth = reactive({ username: "", password: "", displayName: "" }),
    register = ref(false),
    showPassword = ref(false);
  const manager = computed(() => user.value && user.value.role !== "STUDENT"),
    admin = computed(() => user.value?.role === "ADMIN");
  const roles = {
    ADMIN: "平台管理员",
    ORGANIZER: "讲座主办方",
    STUDENT: "学生",
  };
  const statusNames = {
    DRAFT: "草稿",
    REG_OPEN: "报名中",
    CHECKIN_OPEN: "签到中",
    IN_PROGRESS: "进行中",
    FEEDBACK_OPEN: "反馈中",
    CLOSED: "已结束",
    CANCELLED: "已取消",
  };
  const stages = [
    "DRAFT",
    "REG_OPEN",
    "CHECKIN_OPEN",
    "IN_PROGRESS",
    "FEEDBACK_OPEN",
    "CLOSED",
  ];
  const actionLabels = {
    PUBLISH: "发布讲座",
    OPEN_CHECKIN: "开放签到",
    START: "开始讲座",
    FINISH: "开放反馈",
    CLOSE: "结束讲座",
    CANCEL: "取消讲座",
  };
  const nextAction = {
    DRAFT: "PUBLISH",
    REG_OPEN: "OPEN_CHECKIN",
    CHECKIN_OPEN: "START",
    IN_PROGRESS: "FINISH",
    FEEDBACK_OPEN: "CLOSE",
  };
  const categories = ["科技前沿", "人文艺术", "职业成长", "学术研究"];
  const query = reactive({
    keyword: "",
    status: "",
    category: "",
    page: 1,
    size: 12,
    onDate: "",
  });
  const lectures = ref([]),
    total = ref(0),
    counts = ref({}),
    venues = ref([]),
    users = ref([]),
    userTotal = ref(0),
    userPage = ref(1),
    userKeyword = ref("");
  const selected = ref(null),
    logs = ref([]),
    modal = ref(null),
    editingId = ref(null),
    transitionAction = ref(""),
    remark = ref("");
  const form = reactive({}),
    venueForm = reactive({}),
    userForm = reactive({}),
    password = reactive({ oldPassword: "", newPassword: "", confirm: "" });
  const fieldError = ref("");
  const pageTitle = computed(
    () =>
      ({
        lectures: manager.value ? "讲座管理" : "发现讲座",
        venues: "场地管理",
        users: "用户管理",
        profile: "账号设置",
      })[nav.value] ||
      currentExtension.value?.label ||
      "页面未找到",
  );
  const pages = computed(() =>
    Math.max(1, Math.ceil(total.value / query.size)),
  );
  const viewMode = ref(null);
  const displayMode = computed(
    () => viewMode.value || (manager.value ? "list" : "cards"),
  );
  const showSpotlight = ref(true);
  const spotlight = computed(
    () =>
      lectures.value.find((l) => l.status === "REG_OPEN") ||
      lectures.value.find((l) =>
        ["CHECKIN_OPEN", "IN_PROGRESS"].includes(l.status),
      ) ||
      lectures.value[0],
  );
  const featureTitleLines = computed(() => {
    const title = spotlight.value?.title || "";
    const separator = title.indexOf("：");
    return separator >= 0
      ? [title.slice(0, separator + 1), title.slice(separator + 1)]
      : [title];
  });
  const totalCount = computed(() =>
    Object.values(counts.value).reduce((a, b) => a + Number(b), 0),
  );
  const activeCount = computed(
    () =>
      Number(counts.value.REG_OPEN || 0) +
      Number(counts.value.CHECKIN_OPEN || 0) +
      Number(counts.value.IN_PROGRESS || 0) +
      Number(counts.value.FEEDBACK_OPEN || 0),
  );
  const listRequest = createLatestRequest(),
    detailRequest = createLatestRequest(),
    usersRequest = createLatestRequest(),
    overviewRequest = createLatestRequest(),
    venuesRequest = createLatestRequest();
  const todayCount = ref(0),
    detailLoading = ref(false),
    compact = ref(true),
    now = ref(Date.now());
  const availability = computed(() =>
    actionAvailability(selected.value, now.value),
  );
  const editor = useEditorGuard({
    user,
    modal,
    editingId,
    form,
    venueForm,
    userForm,
    remark,
    busy,
    password,
    nav,
  });
  const {
    discardPrompt,
    recoverableDraft,
    draftStatus,
    restoreDraft,
    removeDraft,
    settleLeave,
    stashAndClose,
  } = editor;
  let clockTimer;
  const cancelReads = () =>
    [
      listRequest,
      detailRequest,
      usersRequest,
      overviewRequest,
      venuesRequest,
    ].forEach((r) => r.cancel());
  let navigationTrigger;
  watch(mobile, async (open) => {
    if (open) {
      navigationTrigger = document.activeElement;
      await nextTick();
      document.querySelector(".mobile-nav-close")?.focus();
    } else if (
      navigationTrigger?.isConnected &&
      navigationTrigger.getClientRects().length
    ) {
      await nextTick();
      navigationTrigger.focus();
    }
  });
  watch([modal, mobile, discardPrompt], ([dialog, navigation, discard]) => {
    document.body.style.overflow =
      dialog || navigation || discard ? "hidden" : "";
  });
  function onResize() {
    if (window.innerWidth > 700) mobile.value = false;
  }
  function trapFocus(event) {
    if (event.key !== "Tab") return;
    const elements = [
      ...event.currentTarget.querySelectorAll(
        "button:not(:disabled), input:not(:disabled), select:not(:disabled), textarea:not(:disabled), a[href]",
      ),
    ].filter((el) => el.getClientRects().length);
    const first = elements[0],
      last = elements[elements.length - 1];
    if (event.shiftKey && document.activeElement === first) {
      event.preventDefault();
      last?.focus();
    } else if (!event.shiftKey && document.activeElement === last) {
      event.preventDefault();
      first?.focus();
    }
  }
  function date(s) {
    return s
      ? new Date(s).toLocaleDateString("zh-CN", {
          month: "2-digit",
          day: "2-digit",
        })
      : "—";
  }
  function datetime(s) {
    return s ? s.replace("T", " ").slice(0, 16) : "—";
  }
  function time(s) {
    return s ? s.slice(11, 16) : "—";
  }
  function month(s) {
    return s ? String(new Date(s).getMonth() + 1).padStart(2, "0") : "--";
  }
  function day(s) {
    return s ? String(new Date(s).getDate()).padStart(2, "0") : "--";
  }
  async function logout(force = false) {
    if (force !== true && !(await editor.askLeave())) return;
    cancelReads();
    sessionStorage.removeItem("t29-token");
    user.value = null;
    selected.value = null;
    modal.value = null;
    viewMode.value = null;
    lectures.value = [];
    users.value = [];
    venues.value = [];
    counts.value = {};
    logs.value = [];
    failure.value = "";
    auth.password = "";
    mobile.value = false;
    Object.assign(password, { oldPassword: "", newPassword: "", confirm: "" });
  }
  function expired() {
    logout(true);
    failure.value = "登录已失效，请重新登录";
  }
  async function signIn() {
    failure.value = "";
    busy.value = true;
    try {
      if (register.value) {
        await api("/auth/register", { method: "POST", body: auth });
        register.value = false;
        toast("注册成功，请使用新账号登录");
        auth.password = "";
      } else {
        const data = await api("/auth/login", {
          method: "POST",
          body: { username: auth.username, password: auth.password },
        });
        sessionStorage.setItem("t29-token", data.token);
        user.value = data.user;
        await initialize();
        await syncRoute();
      }
    } catch (e) {
      failure.value = e.message;
    } finally {
      busy.value = false;
    }
  }
  async function initialize() {
    await Promise.all([loadVenues(), loadOverview()]);
  }
  async function loadLectures() {
    const submitted = { ...query };
    const params = new URLSearchParams(
      Object.entries(submitted).filter(([, v]) => v !== ""),
    );
    await listRequest.run((signal) => api("/lectures?" + params, { signal }), {
      start: () => {
        loading.value = true;
        failure.value = "";
        lectures.value = [];
      },
      success: (data) => {
        lectures.value = data.records;
        total.value = data.total;
        showSpotlight.value =
          !submitted.keyword &&
          !submitted.status &&
          !submitted.category &&
          !submitted.onDate &&
          submitted.page === 1;
      },
      error: (e) => {
        failure.value = e.message;
        total.value = 0;
      },
      finish: () => (loading.value = false),
    });
  }
  async function loadOverview() {
    if (!manager.value) return;
    await overviewRequest.run(
      async (signal) =>
        Promise.all([
          api("/lectures/overview", { signal }),
          api("/lectures?size=1&onDate=" + localDate(), { signal }),
        ]),
      {
        success: ([list, today]) => {
          counts.value = Object.fromEntries(
            list.map((x) => [x.status, x.count]),
          );
          todayCount.value = today.total;
        },
        error: (e) => (failure.value = e.message),
      },
    );
  }
  async function loadVenues() {
    await venuesRequest.run((signal) => api("/venues", { signal }), {
      success: (data) => (venues.value = data),
      error: (e) => (failure.value = e.message),
    });
  }
  async function loadUsers() {
    const params = new URLSearchParams({
      page: userPage.value,
      size: 10,
      keyword: userKeyword.value,
    });
    await usersRequest.run((signal) => api("/users?" + params, { signal }), {
      start: () => {
        loading.value = true;
        failure.value = "";
        users.value = [];
      },
      success: (d) => {
        users.value = d.records;
        userTotal.value = d.total;
      },
      error: (e) => (failure.value = e.message),
      finish: () => (loading.value = false),
    });
  }
  function navigate(n) {
    const target = ["lectures", "venues", "users", "profile"].includes(n)
      ? {
          name: n,
          query:
            n === "lectures"
              ? {
                  ...queryParams(query),
                  ...(viewMode.value ? { view: viewMode.value } : {}),
                }
              : {},
        }
      : { name: "extension", params: { key: n } };
    if (router.resolve(target).fullPath === router.currentRoute.value.fullPath)
      syncRoute();
    else router.push(target);
  }
  function search() {
    query.page = 1;
    commitQuery();
  }
  function filter(status) {
    query.status = status;
    query.onDate = "";
    search();
  }
  function openLecture(l) {
    if (
      router.currentRoute.value.name === "lecture" &&
      String(router.currentRoute.value.params.id) === String(l.id)
    )
      return loadDetail(l.id);
    return router.push({
      name: "lecture",
      params: { id: l.id },
      query: {
        ...queryParams(query),
        ...(viewMode.value ? { view: viewMode.value } : {}),
      },
    });
  }
  function openEditor(l = null) {
    fieldError.value = "";
    editingId.value = l?.id || null;
    Object.keys(form).forEach((k) => delete form[k]);
    Object.assign(
      form,
      l
        ? Object.fromEntries(
            [
              "title",
              "summary",
              "speaker",
              "category",
              "coverKey",
              "venueId",
              "capacity",
              "registrationDeadline",
              "checkinOpenAt",
              "startAt",
              "endAt",
              "feedbackDeadline",
              "version",
            ].map((k) => [k, l[k]]),
          )
        : {
            title: "",
            summary: "",
            speaker: "",
            category: categories[0],
            coverKey: "auto",
            venueId: venues.value.find((v) => v.enabled)?.id,
            capacity: 60,
            registrationDeadline: "",
            checkinOpenAt: "",
            startAt: "",
            endAt: "",
            feedbackDeadline: "",
          },
    );
    modal.value = "lecture";
    editor.findDraft();
  }
  async function saveLecture() {
    fieldError.value = "";
    busy.value = true;
    try {
      const body = { ...form };
      await api("/lectures" + (editingId.value ? "/" + editingId.value : ""), {
        method: editingId.value ? "PUT" : "POST",
        body,
      });
      if (!editingId.value) removeDraft();
      modal.value = null;
      toast(editingId.value ? "草稿已保存" : "讲座草稿已创建");
      await initialize();
      await loadLectures();
      if (editingId.value) await openLecture({ id: editingId.value });
    } catch (e) {
      fieldError.value = e.message;
    } finally {
      busy.value = false;
    }
  }
  function askTransition(action) {
    if (action !== "CANCEL" && !availability.value.enabled) return;
    transitionAction.value = action;
    remark.value = "";
    fieldError.value = "";
    modal.value = "transition";
  }
  async function transition() {
    busy.value = true;
    fieldError.value = "";
    try {
      selected.value = await api(
        "/lectures/" + selected.value.id + "/transitions",
        {
          method: "POST",
          body: {
            action: transitionAction.value,
            version: selected.value.version,
            remark: remark.value,
          },
        },
      );
      modal.value = null;
      toast("状态更新成功");
      await openLecture(selected.value);
      await initialize();
    } catch (e) {
      fieldError.value = e.message;
    } finally {
      busy.value = false;
    }
  }
  function editVenue(v = null) {
    editingId.value = v?.id || null;
    Object.assign(
      venueForm,
      v || { name: "", location: "", capacity: 100, enabled: 1 },
    );
    fieldError.value = "";
    modal.value = "venue";
  }
  async function saveVenue() {
    busy.value = true;
    fieldError.value = "";
    try {
      await api("/venues" + (editingId.value ? "/" + editingId.value : ""), {
        method: editingId.value ? "PUT" : "POST",
        body: Object.fromEntries(
          ["name", "location", "capacity", "enabled"].map((k) => [
            k,
            venueForm[k],
          ]),
        ),
      });
      modal.value = null;
      await loadVenues();
      toast("场地信息已保存");
    } catch (e) {
      fieldError.value = e.message;
    } finally {
      busy.value = false;
    }
  }
  function editUser(u) {
    editingId.value = u.id;
    Object.assign(userForm, {
      role: u.role,
      enabled: u.enabled,
      displayName: u.displayName,
    });
    fieldError.value = "";
    modal.value = "user";
  }
  async function saveUser() {
    busy.value = true;
    fieldError.value = "";
    try {
      await api("/users/" + editingId.value, {
        method: "PATCH",
        body: { role: userForm.role, enabled: userForm.enabled },
      });
      modal.value = null;
      await loadUsers();
      toast("账号已更新，旧登录凭证已失效");
    } catch (e) {
      fieldError.value = e.message;
    } finally {
      busy.value = false;
    }
  }
  async function changePassword() {
    failure.value = "";
    if (password.newPassword !== password.confirm) {
      failure.value = "两次新密码不一致";
      return;
    }
    busy.value = true;
    try {
      await api("/auth/password", {
        method: "PUT",
        body: {
          oldPassword: password.oldPassword,
          newPassword: password.newPassword,
        },
      });
      logout(true);
      toast("密码修改成功，请重新登录");
      Object.assign(password, {
        oldPassword: "",
        newPassword: "",
        confirm: "",
      });
    } catch (e) {
      failure.value = e.message;
    } finally {
      busy.value = false;
    }
  }
  async function closeModal() {
    if (await editor.askLeave()) modal.value = null;
  }
  function onKey(e) {
    if (e.key === "Escape") {
      if (discardPrompt.value) settleLeave(false);
      else if (modal.value) closeModal();
      mobile.value = false;
    }
  }
  onMounted(async () => {
    window.addEventListener("session-expired", expired);
    window.addEventListener("keydown", onKey);
    window.addEventListener("resize", onResize);
    clockTimer = setInterval(() => (now.value = Date.now()), 15000);
    if (sessionStorage.getItem("t29-token"))
      try {
        user.value = await api("/auth/me");
        await initialize();
      } catch (e) {
        logout(true);
      }
    ready.value = true;
    await router.isReady();
    await syncRoute();
  });
  onUnmounted(() => {
    clearTimeout(toastTimer);
    clearInterval(clockTimer);
    cancelReads();
    removeRouteGuard();
    window.removeEventListener("session-expired", expired);
    window.removeEventListener("keydown", onKey);
    window.removeEventListener("resize", onResize);
  });

  function commitQuery() {
    const target = {
      name: "lectures",
      query: {
        ...queryParams(query),
        ...(viewMode.value ? { view: viewMode.value } : {}),
      },
    };
    if (router.resolve(target).fullPath === router.currentRoute.value.fullPath)
      loadLectures();
    else router.push(target);
  }
  function changePage(page) {
    query.page = page;
    commitQuery();
  }
  function setViewMode(mode) {
    viewMode.value = mode;
    router.replace({
      query: { ...router.currentRoute.value.query, view: mode },
    });
  }
  function filterToday() {
    Object.assign(query, {
      status: "",
      category: "",
      keyword: "",
      onDate: localDate(),
      page: 1,
    });
    commitQuery();
  }
  function clearFilters() {
    Object.assign(query, {
      status: "",
      category: "",
      keyword: "",
      onDate: "",
      page: 1,
    });
    commitQuery();
  }
  async function loadDetail(id) {
    const isManager = manager.value;
    await detailRequest.run(
      async (signal) => {
        const lecture = await api("/lectures/" + id, { signal });
        const records = isManager
          ? await api("/lectures/" + id + "/status-logs", { signal })
          : [];
        return { lecture, records };
      },
      {
        start: () => {
          detailLoading.value = true;
          selected.value = null;
          logs.value = [];
          failure.value = "";
        },
        success: ({ lecture, records }) => {
          selected.value = lecture;
          logs.value = records;
        },
        error: (e) => (failure.value = e.message),
        finish: () => (detailLoading.value = false),
      },
    );
  }
  async function syncRoute() {
    if (!user.value) return;
    const route = router.currentRoute.value;
    if (route.name !== "users") usersRequest.cancel();
    if (route.name !== "lectures") listRequest.cancel();
    mobile.value = false;
    failure.value = "";
    if (route.meta.roles && !route.meta.roles.includes(user.value.role)) {
      await router.replace({ name: "lectures" });
      toast("当前账号无权访问该页面");
      return;
    }
    nav.value =
      route.name === "lecture"
        ? "lectures"
        : route.name === "extension"
          ? String(route.params.key)
          : route.name;
    if (route.name === "lecture") {
      Object.assign(query, normalizeQuery(route.query));
      viewMode.value = ["cards", "list"].includes(route.query.view)
        ? route.query.view
        : null;
      await loadDetail(route.params.id);
      return;
    }
    detailRequest.cancel();
    selected.value = null;
    detailLoading.value = false;
    if (route.name === "lectures") {
      Object.assign(query, normalizeQuery(route.query));
      viewMode.value = ["cards", "list"].includes(route.query.view)
        ? route.query.view
        : null;
      await loadLectures();
    } else {
      listRequest.cancel();
      loading.value = false;
      if (route.name === "users") {
        userPage.value = normalizeQuery(route.query).page;
        userKeyword.value =
          typeof route.query.keyword === "string" ? route.query.keyword : "";
        await loadUsers();
      }
      if (route.name === "venues") await loadVenues();
    }
  }
  function searchUsers(page = 1) {
    userPage.value = page;
    const target = {
      name: "users",
      query: {
        ...(page > 1 ? { page } : {}),
        ...(userKeyword.value ? { keyword: userKeyword.value } : {}),
      },
    };
    if (router.resolve(target).fullPath === router.currentRoute.value.fullPath)
      loadUsers();
    else router.push(target);
  }
  const removeRouteGuard = router.beforeEach(async () => {
    if (!(await editor.askLeave())) return false;
    modal.value = null;
  });
  watch(
    () => router.currentRoute.value.fullPath,
    () => {
      if (ready.value) syncRoute();
    },
  );
  return {
    todayCount,
    compact,
    detailLoading,
    availability,
    discardPrompt,
    recoverableDraft,
    draftStatus,
    restoreDraft,
    removeDraft,
    settleLeave,
    stashAndClose,
    changePage,
    setViewMode,
    filterToday,
    clearFilters,
    searchUsers,
    loadDetail,
    docsUrl,
    allowedExtensions,
    allowedPanels,
    currentExtension,
    user,
    ready,
    nav,
    notice,
    failure,
    busy,
    loading,
    mobile,
    toastTimer,
    toast,
    auth,
    register,
    showPassword,
    manager,
    admin,
    roles,
    statusNames,
    stages,
    actionLabels,
    nextAction,
    categories,
    query,
    lectures,
    total,
    counts,
    venues,
    users,
    userTotal,
    userPage,
    userKeyword,
    selected,
    logs,
    modal,
    editingId,
    transitionAction,
    remark,
    form,
    venueForm,
    userForm,
    password,
    fieldError,
    pageTitle,
    pages,
    viewMode,
    displayMode,
    showSpotlight,
    spotlight,
    featureTitleLines,
    totalCount,
    activeCount,
    navigationTrigger,
    onResize,
    trapFocus,
    date,
    datetime,
    time,
    month,
    day,
    logout,
    expired,
    signIn,
    initialize,
    loadLectures,
    loadOverview,
    loadVenues,
    loadUsers,
    navigate,
    search,
    filter,
    openLecture,
    openEditor,
    saveLecture,
    askTransition,
    transition,
    editVenue,
    saveVenue,
    editUser,
    saveUser,
    changePassword,
    closeModal,
    onKey,
  };
}
