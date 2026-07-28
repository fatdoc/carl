#!/usr/bin/env bash
# 安装扫码登录所需的 Chromium 浏览器（patchright / playwright）
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT_DIR"

if command -v uv >/dev/null 2>&1; then
  echo ">>> 使用 uv 安装 patchright Chromium ..."
  uv pip install -e ".[service]" >/dev/null 2>&1 || uv sync --extra service
  uv run patchright install chromium
else
  echo ">>> 使用当前 Python 安装 patchright Chromium ..."
  python3 -m pip install -e ".[service]"
  python3 -m patchright install chromium
fi

echo ">>> 安装完成。请重启 sau_service："
echo "    cd social-auto-upload && uv run python -m sau_service.main"
