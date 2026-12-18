export function spotlightPosition(clientX, clientY, bounds) {
  return {
    x: Math.max(0, Math.min(clientX - bounds.left, bounds.width)),
    y: Math.max(0, Math.min(clientY - bounds.top, bounds.height)),
  };
}

export function allowsEntrance(preference) {
  return preference?.matches === false;
}

const cleanups = new WeakMap();

// 仅在进入视口后启动动画，首屏和不支持观察器的环境始终可读。
export const vLectureEntrance = {
  mounted(element, { value: selector }) {
    const preference = window.matchMedia?.("(prefers-reduced-motion: reduce)");
    if (!allowsEntrance(preference) || !window.IntersectionObserver) return;
    const targets = selector ? element.querySelectorAll(selector) : [element];
    const visible = new Set();
    const observer = new window.IntersectionObserver((entries) => {
      for (const { target, isIntersecting } of entries) {
        if (!isIntersecting) continue;
        observer.unobserve(target);
        if (!preference.matches && !target.matches(":focus-within")) {
          target.classList.add("campus-reveal");
          visible.add(target);
        }
      }
    });
    targets.forEach((target) => observer.observe(target));
    const dispose = () => {
      observer.disconnect();
      visible.forEach((target) => target.classList.remove("campus-reveal"));
      preference.removeEventListener("change", dispose);
      cleanups.delete(element);
    };
    preference.addEventListener("change", dispose);
    cleanups.set(element, dispose);
  },
  beforeUnmount(element) {
    cleanups.get(element)?.();
  },
};
