#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
echo "3188465637c2be40246ffdfb24230f185dabc906a8be5440f59aa254ccf0c89c  upload/Cerberus-3.2.apk" | sha256sum -c -
sha256sum -c dependencies.sha256
mkdir -p classes dex classes/abi
unzip -p upload/Cerberus-3.2.apk classes.dex >orig.dex
bash patch/run
A=tc/sdk/platforms/android-34/android.jar
B=tc/sdk/build-tools/34.0.0
tc/jdk/bin/javac -parameters -source 8 -target 8 -cp "$A" -d classes/abi stub/MainActivity.java stub/Core.java stub/Api.java stub/Search.java
tc/jdk/bin/javac -parameters -source 8 -target 8 -cp "$A":classes/abi:tc/jars/gson-2.10.jar -d classes *.java
"$B/d8" --lib "$A" --classpath classes/abi --min-api 26 --output dex tc/jars/gson-2.10.jar classes/sk/jakub/cerber3d/*.class
python3 - <<'PY'
import zipfile
with zipfile.ZipFile('upload/Cerberus-3.2.apk') as src,zipfile.ZipFile('raw.apk','w') as dst:
 for f in src.namelist():
  if f.startswith('META-INF'):continue
  b=open("base.dex","rb").read() if f=="classes.dex" else src.read(f)
  if f=='AndroidManifest.xml':
   for a,c in [('sk.jakub.cerberus','sk.jakub.cerber3d'),('Cerberus','Cerberus')]:
    b=b.replace(a.encode('utf-16le'),c.encode('utf-16le'))
   import struct
   buf=bytearray(b)
   pos=b.index("3.2".encode("utf-16le"))-2
   size,count=struct.unpack_from("<II",b,12)
   start=8+struct.unpack_from("<I",b,28)[0]
   for j in range(count):
    off=36+4*j
    val=struct.unpack_from("<I",b,off)[0]
    if start+val>pos:struct.pack_into("<I",buf,off,val+4)
   struct.pack_into("<I",buf,12,size+4)
   struct.pack_into("<I",buf,4,len(b)+4)
   buf[pos:pos+8]=bytes([5,0])+"4.0.3".encode("utf-16le")
   b=bytes(buf).replace(bytes.fromhex('0800001013000000'),bytes.fromhex('0800001021000000'))
  dst.writestr(f,b)
 dst.write('gson-notice','assets/gson-notice.txt')
 dst.write('dex/classes.dex','classes2.dex')
PY
"$B/zipalign" -f 4 raw.apk aligned.apk
mkdir -p dist
out=dist/Cerberus-4.0.3-3D.apk
"$B/apksigner" sign --ks "${CERBERUS_STORE:?}" --ks-pass env:CERBERUS_PASSWORD --out "$out" aligned.apk
"$B/apksigner" verify --verbose "$out"
"$B/aapt" dump badging "$out"|sed -n '1,12p'
