#!/usr/bin/env bash
# Builds the test server the docs pictures are taken on (see SHOTS.md).
#   tools/docs-guide/install.sh          keep the world if there is one
#   tools/docs-guide/install.sh --fresh  start over with a new world and plugin folder
# Then start it with (from ../test-servers):
#   ./start.sh profiles/pluginguard-docs-26.3 ../PluginGuard/build/libs/PluginGuard-<version>.jar \
#     profiles/pluginguard-docs-26.3/testplugins/*.jar
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
SERVER="$HERE/../../../test-servers/profiles/pluginguard-docs-26.3"

if [ "${1:-}" = "--fresh" ]; then
    rm -rf "$SERVER/world" "$SERVER/world_nether" "$SERVER/world_the_end" "$SERVER/plugins/PluginGuard"
fi
mkdir -p "$SERVER/plugins" "$SERVER/testplugins"
echo "paper-26.3-258.jar" > "$SERVER/server-jar"
echo "eula=true" > "$SERVER/eula.txt"

cat > "$SERVER/server.properties" <<PROPS
server-port=25599
online-mode=false
spawn-protection=0
view-distance=4
simulation-distance=4
level-seed=emerald-smp
difficulty=peaceful
gamemode=survival
motd=Emerald SMP
white-list=false
broadcast-console-to-ops=false
PROPS

# Four made-up plugins, so there is something to hide: HomesPlus, ShopKeeper and LandClaims
# only answer their commands, DocsHelper gives the test player single permissions from the
# console ("docsperm BSTester pluginguard.alerts true"). Built with the 1.21.1 Paper API.
JAVA_BIN="${JAVA_BIN:-$(ls -d "$HOME"/.sdkman/candidates/java/21*/bin | head -1)}"
CP=$(find "$HOME/.gradle/caches/modules-2" \( -name "paper-api-1.21.1-R0.1-*.jar" -o -name "bungeecord-chat-*.jar" \
    -o -name "adventure-api-4*.jar" -o -name "adventure-key-4*.jar" \) ! -name "*sources*" | tr '\n' ':')
WORK="$(mktemp -d)"
"$JAVA_BIN/javac" --release 21 -cp "$CP" -d "$WORK/classes" "$HERE"/stand-ins/*.java
make_jar() {
    rm -rf "$WORK/stage" && mkdir "$WORK/stage" && cp -r "$WORK/classes/docs" "$WORK/stage/"
    printf "name: %s\nversion: '1.0'\nmain: %s\napi-version: '1.21'\nfolia-supported: true\ncommands:\n%s\n" \
        "$1" "$2" "$3" > "$WORK/stage/plugin.yml"
    (cd "$WORK/stage" && "$JAVA_BIN/jar" cf "$SERVER/testplugins/$1.jar" .)
}
make_jar HomesPlus docs.Dummy "  home: {description: Go home}
  sethome: {description: Set your home}
  homes: {description: List your homes}"
make_jar ShopKeeper docs.Dummy "  shop: {description: Open the shop}
  sell: {description: Sell the item in your hand}"
make_jar LandClaims docs.Dummy "  claim: {description: Claim land}
  claimadmin: {description: Manage every claim, permission: landclaims.admin}"
make_jar DocsHelper docs.Helper "  docsperm: {description: Set a permission for the docs pictures, permission: docs.helper}"
rm -rf "$WORK"
echo "Server ready in $SERVER"
