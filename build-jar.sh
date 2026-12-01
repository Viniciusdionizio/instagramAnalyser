#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

nome="InstagramAnalyser-win"
destino="dist/$nome"

rm -rf build dist
mkdir -p build "$destino/lib"

javac --release 17 -encoding UTF-8 -cp "lib/*" -d build \
  src/*.java src/modelo/*.java src/modelo/historico/*.java src/ui/*.java

jar --create --file "$destino/InstagramAnalyser.jar" --manifest packaging/MANIFEST.MF -C build .

cp lib/sqlite-jdbc-3.54.1.0.jar "$destino/lib/"
cp packaging/InstagramAnalyser.bat "$destino/"
cp packaging/LEIA-ME.txt "$destino/"

(cd dist && zip -qr "$nome.zip" "$nome")

echo "Pacote gerado: $destino"
echo "Zip gerado: dist/$nome.zip"
