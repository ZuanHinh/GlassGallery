# Switches the build on GitHub from the debug APK to the release APK (much faster app).
# Signed with the same key, so it installs over the app you have. Safe to run twice.
set -e
cd ~/GlassGallery
G=androidApp/build.gradle.kts
W=.github/workflows/build-apk.yml
if ! grep -q "FAST-RELEASE" "$G"; then
  cat >> "$G" <<'KTS'

// FAST-RELEASE: a release build (not debuggable), signed with the usual key, without code shrinking
android {
    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = false
            isShrinkResources = false
        }
    }
    lint {
        checkReleaseBuilds = false
    }
}
KTS
fi
sed -i 's/:androidApp:assembleDebug/:androidApp:assembleRelease/; s#outputs/apk/debug/#outputs/apk/release/#g; s/name: Build debug APK/name: Build release APK/' "$W"
echo "--- kiểm tra ---"
grep -n "assemble\|outputs/apk" "$W"
