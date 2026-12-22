# syntax=docker/dockerfile:1
# --- 环境配置 ---
# 使用 Node.js 官方镜像 版本26（Active LTS）
FROM node:26-slim AS base
# 安装系统 CA 证书（Go 工具链下载模块需要；slim 镜像默认缺失）
RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates \
    && rm -rf /var/lib/apt/lists/*
# Node.js 26 起不再内置 Corepack；直接全局安装与 package.json#packageManager 一致的 pnpm
RUN npm install -g pnpm@11.5.0

# --- 构建 ---
FROM base AS builder
# 设置容器内的操作目录
WORKDIR /app

# ttsc 插件缓存（typia/@nestia/core 原生 transform 的 Go 编译产物）与 Go 构建缓存
# 仅作为 BuildKit cache mount 目标使用，不进入最终镜像
ENV TTSC_CACHE_DIR="/app/.ttsc-cache" \
    TTSC_GO_CACHE_DIR="/app/.go-cache"

# 复制配置、依赖文件
COPY package.json pnpm-lock.yaml pnpm-workspace.yaml ./

# 安装所有依赖（包括 开发依赖）
# --frozen-lockfile 确保不会自动更新 lock 文件
RUN pnpm install --frozen-lockfile

# 复制源代码
COPY . .
# 执行构建（ttsc 首次构建会从 Go 源码编译插件，较慢；cache mount 使后续构建复用编译结果）
RUN --mount=type=cache,target=/app/.ttsc-cache \
    --mount=type=cache,target=/app/.go-cache \
    pnpm run build
# 清理 devDependencies
RUN pnpm prune --prod --ignore-scripts

# --- 运行 ---
FROM base AS runner
WORKDIR /app

# 在 runner 阶段全局安装 PM2（不污染项目依赖）
RUN npm install -g pm2

# 只从构建阶段复制必要文件
COPY --from=builder /app/node_modules ./node_modules
COPY --from=builder /app/package.json ./
COPY --from=builder /app/pnpm-lock.yaml ./
# 从 builder 阶段把编译好的代码 (dist) 复制过来
COPY --from=builder /app/dist ./dist
# i18n
COPY --from=builder /app/src/i18n/generated ./src/i18n/generated
COPY --from=builder /app/src/i18n/locales ./src/i18n/locales
# mail templates (hbs-renderer 运行时从 src/mail/templates 读取)
COPY --from=builder /app/src/mail/templates ./src/mail/templates
# swagger UI 静态文件
COPY --from=builder /app/public/swagger ./public/swagger
# PDF 字体文件
COPY --from=builder /app/assert/font ./assert/font
# PM2 配置文件
COPY --from=builder /app/ecosystem.config.cjs ./
# entrypoint 脚本
COPY docker-entrypoint.sh /docker-entrypoint.sh
RUN chmod +x /docker-entrypoint.sh

# 暴露端口（NestJS 默认 3000）
EXPOSE 3000

# 通过 APP_MODE 环境变量切换启动模式：single(默认) / cluster / pm2
ENTRYPOINT ["/docker-entrypoint.sh"]