#!/usr/bin/env bash
# Compila o APK sem o Android SDK: usa aapt2, r8 e apksig do repositório Maven do Google
# e o jar do Android de código aberto (org.robolectric:android-all).
# Uso: FERRAMENTAS=pasta SAIDA=pasta ./compilar.sh
set -euo pipefail
cd "$(dirname "$0")"
VERSAO_CODIGO=1; VERSAO_NOME=1.0
JAR=$(ls "$FERRAMENTAS"/android-all-*.jar)
mkdir -p "$SAIDA/gen" "$SAIDA/cls" "$SAIDA/dex"
sed 's|<manifest |<manifest package="com.schn.widgetnoticias" |' app/src/main/AndroidManifest.xml > "$SAIDA/AndroidManifest.xml"
"$FERRAMENTAS/aapt2" compile --dir app/src/main/res -o "$SAIDA/res.zip"
"$FERRAMENTAS/aapt2" link -I "$JAR" --manifest "$SAIDA/AndroidManifest.xml" --min-sdk-version 26 --target-sdk-version 35 \
  --version-code $VERSAO_CODIGO --version-name $VERSAO_NOME --java "$SAIDA/gen" -o "$SAIDA/base.apk" "$SAIDA/res.zip"
javac -nowarn --release 17 -cp "$JAR" -d "$SAIDA/cls" $(find app/src/main/java "$SAIDA/gen" -name '*.java')
java -cp "$FERRAMENTAS/r8.jar" com.android.tools.r8.D8 --release --min-api 26 --lib "$JAR" --lib "${JAVA_HOME:-$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")}" --output "$SAIDA/dex" $(find "$SAIDA/cls" -name '*.class')
cp "$SAIDA/base.apk" "$SAIDA/sem-assinatura.apk"
(cd "$SAIDA/dex" && zip -q -0 "$SAIDA/sem-assinatura.apk" classes.dex)
echo "Pronto: $SAIDA/sem-assinatura.apk"
