#!/bin/sh
# Builds the Pocket Beta jar mod from the patch in this repository.
#
# Required environment variables:
#   PE_APK       path to your own copy of the Minecraft PE 0.2.1 demo APK
#   MC1710_JAR   path to a Minecraft 1.7.10 client jar (for the classic emerald textures)
# Optional:
#   JAVA8_HOME   JDK 8 used by RetroMCP (default: the java on PATH)
#   TOOL_JAVA    Java 11+ used to run tools/BuildRes.java (default: java)
#
# Also place RetroMCP-Java-CLI.jar (v1.2, https://github.com/MCPHackers/RetroMCP-Java/releases)
# in the work/ folder before the first run.
set -e
: "${PE_APK:?set PE_APK to your Minecraft PE 0.2.1 demo APK}"
: "${MC1710_JAR:?set MC1710_JAR to a Minecraft 1.7.10 client jar}"
J8=${JAVA8_HOME:+$JAVA8_HOME/bin/}
TJ=${TOOL_JAVA:-java}
ROOT=$(cd "$(dirname "$0")" && pwd)
W=$ROOT/work
mkdir -p "$W" && cd "$W"
[ -f RetroMCP-Java-CLI.jar ] || { echo "Put RetroMCP-Java-CLI.jar in $W first."; exit 1; }
MCP="${J8}java -jar RetroMCP-Java-CLI.jar"

# 1. Decompile Beta 1.7.3 and apply the Pocket Beta patch (first run only)
if [ ! -d minecraft/src ]; then
  $MCP setup b1.7.3
  $MCP decompile
  find minecraft/src -name '*.java' -exec sed -i 's/\r$//' {} +
  (cd minecraft && git apply "$ROOT/patches/pocketbeta.patch")
fi

# 2. Build textures from your APK and jars
rm -rf apk ref res && mkdir -p apk ref/java ref/emerald res/lang
unzip -q -o "$PE_APK" 'assets/*' -d apk
unzip -q -o jars/minecraft.jar -x 'META-INF/*' '*.class' -d ref/java
unzip -q -o -j "$MC1710_JAR" assets/minecraft/textures/blocks/emerald_ore.png \
  assets/minecraft/textures/blocks/emerald_block.png assets/minecraft/textures/items/emerald.png -d ref/emerald
cp "$ROOT"/custom-textures/*.png "$ROOT"/custom-textures/*.jpg ref/ 2>/dev/null || true
$TJ "$ROOT/tools/BuildRes.java" apk/assets ref/java res

# 3. Language file: vanilla lines, with Pocket Beta's lines replacing or adding keys
tr -d '\r' < ref/java/lang/en_US.lang | awk -F= 'NR==FNR{k[$1]=1;next} !($1 in k)' "$ROOT/lang-overrides.lang" - > res/lang/en_US.lang
cat "$ROOT/lang-overrides.lang" >> res/lang/en_US.lang

# 4. Compile and package
for step in recompile reobfuscate build; do $MCP $step; done
rm -rf jarmod && mkdir jarmod && (cd jarmod && unzip -q ../build/minecraft.zip && cp -r ../res/* .)
rm -f PocketBeta-jarmod.jar && ${J8}jar cf PocketBeta-jarmod.jar -C jarmod .
echo "Built $W/PocketBeta-jarmod.jar"
