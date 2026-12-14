#!/usr/bin/env bash
# Xoá artifact của những lần build ĐÃ có release kèm file APK.
# Chạy publish-releases.sh trước, kiểm tra mục Releases, rồi mới chạy file này.
set -u
REPO="${REPO:-ZuanHinh/GlassGallery}"
WF="${WF:-Build Backdrop Catalog APK}"
echo "Sắp xoá artifact của các bản đã có release. Gõ 'xoa' để tiếp tục:"
read -r OK
[ "$OK" = "xoa" ] || { echo "Đã huỷ."; exit 0; }

gh run list -R "$REPO" -w "$WF" -L 1000 -s success --json databaseId,number \
  --jq '.[] | [.databaseId,.number] | @tsv' </dev/null > $HOME/gg-del.tsv
while IFS=$'\t' read -r RID NUM <&3; do
  TAG="build-$NUM"
  COUNT=$(gh release view "$TAG" -R "$REPO" --json assets --jq '.assets|length' </dev/null 2>/dev/null || echo 0)
  if [ "${COUNT:-0}" -lt 1 ]; then echo "$TAG: chưa có release kèm APK, GIỮ artifact"; continue; fi
  gh api "repos/$REPO/actions/runs/$RID/artifacts" --jq '.artifacts[].id' </dev/null | while read -r A; do
    gh api -X DELETE "repos/$REPO/actions/artifacts/$A" </dev/null >/dev/null && echo "$TAG: đã xoá artifact $A"
  done
done 3< $HOME/gg-del.tsv

# Bộ nhớ đệm của Gradle cũng tính vào hạn mức
gh cache delete --all -R "$REPO" </dev/null 2>/dev/null && echo "Đã xoá bộ nhớ đệm Actions." || echo "(Bỏ qua xoá cache: gh bản cũ không hỗ trợ.)"
echo "Xong."
