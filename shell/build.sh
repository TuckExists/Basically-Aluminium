#!/bin/sh
# Builds the shell APK without Gradle: aapt + javac + d8 + apksigner. Works on x86_64 and arm64 hosts.
set -e
cd "$(dirname "$0")"
T=/workspace/tools; export JAVA_HOME=$(ls -d $T/jdk-17*); J=$JAVA_HOME/bin
AJ=$T/android-13/android.jar
rm -rf out && mkdir -p out/classes out/dex
aapt package -f -M AndroidManifest.xml -I $AJ -F out/unsigned.apk
$J/javac --release 8 -classpath $AJ -Xlint:-options -d out/classes $(find src -name '*.java') 2>&1 | grep -v "bootstrap classpath" || true
$J/java -cp $T/r8.jar com.android.tools.r8.D8 --min-api 31 --lib $AJ --output out/dex $(find out/classes -name '*.class')
(cd out/dex && zip -q ../unsigned.apk classes.dex)
zipalign -f 4 out/unsigned.apk out/aligned.apk
[ -f debug.keystore ] || $J/keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias debug -keyalg RSA -validity 10000 -dname "CN=Basically Aluminium Debug" >/dev/null 2>&1
apksigner sign --ks debug.keystore --ks-pass pass:android --out out/BasicallyAluminiumShell.apk out/aligned.apk
ls -la out/BasicallyAluminiumShell.apk
