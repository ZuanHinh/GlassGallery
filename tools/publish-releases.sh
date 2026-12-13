#!/usr/bin/env bash
# Đăng mọi bản build thành công lên mục Releases.
# Chạy lại được nhiều lần: bản nào có release rồi thì bỏ qua.
# Cần: gh đã đăng nhập (gh auth status), quyền repo.
set -u
REPO="${REPO:-ZuanHinh/GlassGallery}"
WF="${WF:-Build Backdrop Catalog APK}"
WORK="${WORK:-$HOME/gg-releases}"
mkdir -p "$WORK"; cd "$WORK" || exit 1
: > skipped.txt

echo "Đang lấy danh sách các lần build thành công..."
gh run list -R "$REPO" -w "$WF" -L 1000 -s success \
  --json databaseId,number,displayTitle,createdAt,headSha \
  --jq 'sort_by(.number) | .[] | [.databaseId,.number,.headSha,.createdAt,.displayTitle] | @tsv' > runs.tsv </dev/null
TOTAL=$(wc -l < runs.tsv)
echo "Có $TOTAL bản build thành công."

N=0; LASTTAG=""
while IFS=$'\t' read -r RID NUM SHA DATE TITLE <&3; do
  N=$((N+1))
  TAG="build-$NUM"
  LASTTAG="$TAG"
  if gh release view "$TAG" -R "$REPO" >/dev/null 2>&1 </dev/null; then
    echo "[$N/$TOTAL] $TAG: đã có release, bỏ qua"; continue
  fi
  # Lấy tên artifact còn hạn của lần build này (không cần biết trước tên)
  ANAME=$(gh api "repos/$REPO/actions/runs/$RID/artifacts" \
        --jq '[.artifacts[] | select(.expired==false)][0].name // empty' </dev/null)
  if [ -z "$ANAME" ]; then
    echo "[$N/$TOTAL] $TAG: artifact đã hết hạn hoặc không có, bỏ qua"
    echo "$TAG	$TITLE" >> skipped.txt; continue
  fi
  rm -rf dl; mkdir dl
  if ! gh run download "$RID" -R "$REPO" -n "$ANAME" -D dl </dev/null; then
    echo "[$N/$TOTAL] $TAG: tải lỗi, bỏ qua"; echo "$TAG	tải lỗi" >> skipped.txt; continue
  fi
  APK=$(find dl -name "*.apk" | head -n1)
  if [ -z "$APK" ]; then echo "[$N/$TOTAL] $TAG: không thấy APK"; echo "$TAG	không có APK" >> skipped.txt; continue; fi
  FILE="dl/Gallery-build$NUM.apk"; mv "$APK" "$FILE"
  NOTES="$TITLE

Bản build #$NUM, commit $SHA, $DATE."
  if gh release create "$TAG" "$FILE" -R "$REPO" --target "$SHA" \
       --title "Build #$NUM: $TITLE" --notes "$NOTES" --prerelease </dev/null; then
    echo "[$N/$TOTAL] $TAG: đã đăng"
  else
    echo "[$N/$TOTAL] $TAG: tạo release lỗi"; echo "$TAG	tạo release lỗi" >> skipped.txt
  fi
done 3< runs.tsv

# Bản mới nhất thành release "Latest" (không phải pre-release)
if [ -n "$LASTTAG" ]; then
  gh release edit "$LASTTAG" -R "$REPO" --prerelease=false --latest </dev/null || true
fi
rm -rf dl
echo
echo "Xong. Các bản bị bỏ qua (nếu có) nằm trong $WORK/skipped.txt"
