#!/usr/bin/env bash
set -euo pipefail

id=$1
version=$2
loader=$3
export XDG_RUNTIME_DIR="$(mktemp -d)"
export XDG_DATA_HOME="$HOME/arch-game-data"
export XDG_CACHE_HOME="$HOME/arch-game-cache"
export LIBGL_ALWAYS_SOFTWARE=1 ALSOFT_DRIVERS=null
shopt -s nullglob
drivers=(/usr/share/vulkan/icd.d/lvp_icd*.json)
test "${#drivers[@]}" -eq 1
export VK_DRIVER_FILES="${drivers[0]}"

data="$XDG_DATA_HOME/youlauncher"
instance="$data/instances/$id"
game="$instance/.minecraft"
mkdir -p "$game"
printf '{"schema":1,"activeId":"smoke","accounts":[{"id":"smoke","type":"Offline","username":"Player","uuid":"a01e3843-e521-3998-958a-f459800e4d11"}]}\n' > "$data/accounts.json"
printf '{"schema":1,"instance":{"id":"%s","name":"Arch smoke test","gameVersion":"%s","loader":"%s","profileMods":false,"java":{"minMemoryMb":1024,"maxMemoryMb":3072}}}\n' \
  "$id" "$version" "$loader" > "$instance/instance.json"

if [[ "$loader" == Fabric ]]; then
  mkdir -p "$game/mods"
  release="$(curl -fsSL --retry 3 --get \
    --data-urlencode 'loaders=["fabric"]' \
    --data-urlencode "game_versions=[\"$version\"]" \
    'https://api.modrinth.com/v2/project/sodium/version')"
  artifact="$(jq -er '[.[] | select(.version_type == "release") | .files[] | select(.primary)][0] | .url' <<< "$release")"
  checksum="$(jq -er '[.[] | select(.version_type == "release") | .files[] | select(.primary)][0] | .hashes.sha512' <<< "$release")"
  curl -fsSL --retry 3 -o "$game/mods/sodium.jar" "$artifact"
  printf '%s  %s\n' "$checksum" "$game/mods/sodium.jar" | sha512sum -c
fi

xvfb-run -a -s '-screen 0 1280x720x24' bash -euo pipefail -s -- "$id" "$game" "$loader" <<'DISPLAY'
id=$1
game=$2
loader=$3
youlauncher --launch "$id" > "$HOME/arch-$id-launcher.log" 2>&1 &
launcher=$!
trap 'kill "$launcher" 2>/dev/null || true' EXIT
log="$game/logs/latest.log"
for ((elapsed=0;elapsed<360;elapsed+=2)); do
  if ! kill -0 "$launcher" 2>/dev/null; then break; fi
  if [[ -f "$log" ]] && grep -q 'Sound engine started' "$log" && grep -q 'Created: ' "$log"; then
    if [[ "$loader" == Fabric ]]; then grep -Eiq 'sodium' "$log"; fi
    tail -n 25 "$log"
    cp "$log" "$HOME/arch-$id-game.log"
    exit 0
  fi
  sleep 2
done
if [[ -f "$log" ]]; then
  tail -n 50 "$log"
  cp "$log" "$HOME/arch-$id-game.log"
fi
tail -n 50 "$HOME/arch-$id-launcher.log"
exit 1
DISPLAY
