#!/bin/bash
# Adds the video converter library and the file provider that the Share Options need. Safe to run twice.
cd ~/GlassGallery || exit 1
G=app/build.gradle.kts
if grep -q "media3-transformer" "$G"; then
  echo "Thư viện chuyển video: đã có"
elif grep -q "play-services-mlkit-image-labeling" "$G"; then
  sed -i '/play-services-mlkit-image-labeling/a\        implementation("androidx.media3:media3-transformer:1.5.1")' "$G"
  echo "Thư viện chuyển video: đã thêm"
else
  echo "KHÔNG thêm được thư viện: không thấy dòng play-services-mlkit-image-labeling trong $G, hãy gửi mình tệp này"
fi
M=androidApp/src/main/AndroidManifest.xml
if grep -q "FileProvider" "$M"; then
  echo "File provider: đã có"
else
  sed -i 's#</application>#        <provider android:name="androidx.core.content.FileProvider" android:authorities="${applicationId}.shares" android:exported="false" android:grantUriPermissions="true"><meta-data android:name="android.support.FILE_PROVIDER_PATHS" android:resource="@xml/share_paths" /></provider>\n    </application>#' "$M"
  grep -q "FileProvider" "$M" && echo "File provider: đã thêm" || echo "KHÔNG thêm được file provider, hãy gửi mình AndroidManifest.xml"
fi
