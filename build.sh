#!/bin/sh
# Ubuntu: sudo apt install default-jdk aapt apksigner zipalign dalvik-exchange android-sdk-platform-23
set -e
J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf build; mkdir -p build/classes
[ -f release.keystore ] || keytool -genkeypair -keystore release.keystore -storepass "${KS_PASS:?set KS_PASS}" -keypass "$KS_PASS" -alias karl -keyalg RSA -keysize 2048 -validity 10000 -dname CN=Karl
javac -source 8 -target 8 -bootclasspath $J -d build/classes src/com/karl/recipe/*.java
dalvik-exchange --dex --output=build/classes.dex build/classes
aapt package -f -M AndroidManifest.xml -S res -A assets -I $J -F build/raw.apk
(cd build && aapt add raw.apk classes.dex >/dev/null)
zipalign -f 4 build/raw.apk build/aligned.apk
apksigner sign --ks release.keystore --ks-pass env:KS_PASS --out build/MyRecipe.apk build/aligned.apk
apksigner verify build/MyRecipe.apk && echo BUILT build/MyRecipe.apk
