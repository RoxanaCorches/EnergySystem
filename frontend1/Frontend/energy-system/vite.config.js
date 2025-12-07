import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],

  define: {
    global: "globalThis",
  },

  css: {
    postcss: "./postcss.config.cjs",
  },

  server: {
    proxy: {
      "/auth": {
        target: "http://localhost:8082",
        changeOrigin: true,
      },
      "/users": {
        target: "http://localhost:8083",
        changeOrigin: true,
      },
      "/devices": {
        target: "http://localhost:8081",
        changeOrigin: true,
      },
      "/monitoring": {
        target: "http://localhost:8084",
        changeOrigin: true,
      },

    
      "/websocket": {
        target: "http://localhost:8086",
        ws: true,
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/websocket/, "")
      },
    },
  },
});
