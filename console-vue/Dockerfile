# 白码短链前端镜像：Vue 3 + Vite（pnpm 9）构建产物由 Nginx 托管并反代后端
FROM node:22-alpine AS build
ARG VITE_SHORT_LINK_DOMAIN=localhost:8003
WORKDIR /web
RUN corepack enable
COPY console-vue/package.json console-vue/pnpm-lock.yaml ./
RUN corepack pnpm@9 install --frozen-lockfile
COPY console-vue/ ./
ENV VITE_SHORT_LINK_DOMAIN=${VITE_SHORT_LINK_DOMAIN}
RUN corepack pnpm@9 build

FROM nginx:1.27-alpine
COPY deploy/nginx/default.conf /etc/nginx/conf.d/default.conf
COPY --from=build /web/dist /usr/share/nginx/html
EXPOSE 80
HEALTHCHECK --interval=30s --timeout=5s --retries=3 \
  CMD wget -q -O /dev/null http://127.0.0.1/ || exit 1
