#!/bin/bash
set -e
cd "$(dirname "$0")"
export JAVA_HOME=$HOME/workspace/toolchain/jdk
export PATH=$JAVA_HOME/bin:$PATH
SDK=$HOME/workspace/toolchain/android-sdk
BT=$SDK/build-tools/34.0.0
AJAR=$SDK/platforms/android-34/android.jar
VER=2.0.0; CODE=3
rm -rf build && mkdir -p build/classes build/dex build/test-classes
echo "== unit tests =="
javac -encoding UTF-8 -d build/test-classes src/com/shahriar/sakurajade/WorldData.java src/com/shahriar/sakurajade/GameLogic.java tests/TestMain.java
java -cp build/test-classes com.shahriar.sakurajade.TestMain | tee build/test-output.txt
echo "== no-dead-options: every button action handled =="
python3 - <<'PY'
import re,sys,pathlib
s=pathlib.Path("src/com/shahriar/sakurajade/MainActivity.java").read_text()
acts=set(re.findall(r'btn\(c,[^;]*?"([a-z_]+)"\s*[,)]',s))
acts|=set(re.findall(r'new String\[\]\{[^}]*?"([a-z_]+)"\}',s))
handled=set(re.findall(r'a\.equals\("([a-z_]+)"\)',s))
prefixes=("chapter_","mission_","car_","travel_","chat_","weapon_","act_","ferry_route_","secret_mission_")
special={"splash","p","start","pedal_gas","pedal_brake","steer_left","steer_right","story_next","story_prev"}
missing=[a for a in sorted(acts) if a not in handled and a not in special and not a.startswith(prefixes)]
print("button actions:",len(acts),"missing handlers:",missing)
sys.exit(1 if missing else 0)
PY
echo "== compile app =="
javac -encoding UTF-8 -source 8 -target 8 -cp "$AJAR" -d build/classes src/com/shahriar/sakurajade/*.java
$BT/d8 --min-api 26 --lib "$AJAR" --output build/dex build/classes/com/shahriar/sakurajade/*.class
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/unsigned.apk -I "$AJAR" --manifest AndroidManifest.xml -A assets build/res.zip \
  --min-sdk-version 26 --target-sdk-version 34 --version-code $CODE --version-name $VER
cd build/dex && zip -q ../unsigned.apk classes*.dex && cd ../..
$BT/zipalign -f 4 build/unsigned.apk build/aligned.apk
KEYDIR=$HOME/.sakurajade-keys; mkdir -p "$KEYDIR"
if [ ! -f "$KEYDIR/sakurajade.keystore" ]; then
  PASS=$(head -c 24 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 20)
  printf '%s' "$PASS" > "$KEYDIR/keystore-password.txt"; chmod 600 "$KEYDIR/keystore-password.txt"
  keytool -genkeypair -keystore "$KEYDIR/sakurajade.keystore" -alias sakurajade -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass "$PASS" -keypass "$PASS" -dname "CN=Sakura and Jade, O=Shahriar" >/dev/null 2>&1
  echo "created signing keystore in ~/.sakurajade-keys/"
fi
PASS=$(cat "$KEYDIR/keystore-password.txt")
rm -f SakuraJade-v$VER.apk
$BT/apksigner sign --ks "$KEYDIR/sakurajade.keystore" --ks-pass "pass:$PASS" --key-pass "pass:$PASS" \
  --out SakuraJade-v$VER.apk build/aligned.apk
$BT/apksigner verify --verbose SakuraJade-v$VER.apk | head -4
BADGE=$($BT/aapt2 dump badging SakuraJade-v$VER.apk | head -1); echo "$BADGE"
echo "$BADGE" | grep -q "versionCode='$CODE' versionName='$VER'" || { echo VERSION MISMATCH; exit 1; }
cp build/test-output.txt test-output.txt
rm -rf build
ls -lh SakuraJade-v$VER.apk
