#!/usr/bin/env bash
set -euo pipefail

root="${XDG_DATA_HOME:?}/youlauncher"
world="$root/instances/stability/.minecraft/saves/stability"
manifest="$XDG_DATA_HOME/update-fixture.sha256"
case "${1:?}" in
  seed)
    mkdir -p "$world"
    printf '{}\n' > "$root/settings.json"
    printf '{"schema":1,"accounts":[]}\n' > "$root/accounts.json"
    printf 'world fixture\n' > "$world/level.dat"
    printf '{"instance":{"id":"stability","name":"Stability","gameVersion":"1.21.1"}}\n' \
      > "$root/instances/stability/instance.json"
    sha256sum "$root/settings.json" "$root/accounts.json" "$root/instances/stability/instance.json" \
      "$world/level.dat" > "$manifest"
    ;;
  check) sha256sum -c "$manifest" ;;
  *) exit 2 ;;
esac
