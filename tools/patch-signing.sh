#!/data/data/com.termux/files/usr/bin/bash
# Makes the build take the signing key from GitHub Secrets instead of the repo
set -e
cd ~/GlassGallery
F=androidApp/build.gradle.kts
if ! gh secret list | grep -q KEYSTORE_BASE64 || ! gh secret list | grep -q KEYSTORE_PASSWORD; then
  echo "Chưa có secret KEYSTORE_BASE64 / KEYSTORE_PASSWORD. Làm xong bước đưa khóa vào Secrets rồi chạy lại."
  exit 1
fi
if grep -q KEYSTORE_FILE "$F"; then
  echo "build.gradle.kts đã được sửa rồi."
else
  sed -i \
    -e 's|^\([[:space:]]*\)storeFile = file("gallery.keystore")|\1val ksEnv = System.getenv("KEYSTORE_FILE")\n\1if (ksEnv != null) {\n\1    storeFile = file(ksEnv)|' \
    -e 's|storePassword = "[^"]*"|    storePassword = System.getenv("KEYSTORE_PASSWORD")|' \
    -e 's|keyAlias = "gallery"|    keyAlias = System.getenv("KEY_ALIAS") ?: "gallery"|' \
    -e 's|^\([[:space:]]*\)keyPassword = "[^"]*"|\1    keyPassword = System.getenv("KEYSTORE_PASSWORD")\n\1}|' \
    "$F"
fi
grep -q 'gallery.keystore' .gitignore 2>/dev/null || echo 'androidApp/gallery.keystore' >> .gitignore
git rm --cached -q androidApp/gallery.keystore 2>/dev/null || true
echo "---- đoạn ký đã sửa ----"
grep -n -A12 'signingConfigs' "$F"
echo "Tệp khóa vẫn còn trong thư mục này (chỉ bị bỏ khỏi git). Đừng xóa nó, hãy sao lưu."
