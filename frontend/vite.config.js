import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";
const apiTarget = process.env.VITE_PROXY_TARGET || "http://127.0.0.1:8080";
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      "/api": {
        target: apiTarget,
        changeOrigin: true,
        configure(proxy) {
          proxy.on("proxyReq", (outgoing, request) => {
            // 仅对本机同源页面同步转发后的来源，其他来源仍由后端校验。
            const { host, origin } = request.headers;
            if (/^(127\.0\.0\.1|localhost):\d+$/.test(host) && origin === "http://" + host) {
              outgoing.setHeader("Origin", new URL(apiTarget).origin);
            }
          });
        },
      },
    },
  },
});
