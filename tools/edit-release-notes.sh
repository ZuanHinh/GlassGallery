#!/usr/bin/env bash
# Sửa mô tả cho một release:  tools/edit-release-notes.sh build-105 "Mô tả mới..."
# Hoặc nạp mô tả từ file:      tools/edit-release-notes.sh build-105 -f mota.md
set -u
REPO="${REPO:-ZuanHinh/GlassGallery}"
TAG="${1:?thiếu tag, ví dụ build-105}"; shift
if [ "${1:-}" = "-f" ]; then gh release edit "$TAG" -R "$REPO" --notes-file "${2:?thiếu file}"
else gh release edit "$TAG" -R "$REPO" --notes "${1:?thiếu mô tả}"; fi
