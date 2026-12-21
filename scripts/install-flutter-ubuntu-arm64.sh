#!/usr/bin/env bash
# Installs Flutter and Dart inside a Linux ARM64 guest only when the official
# Flutter archive for the guest architecture is available.
set -Eeuo pipefail
if [[ "$(uname -s)" != Linux || "$(uname -m)" != aarch64 ]]; then
  echo "This installer requires Linux ARM64 (aarch64)." >&2
  exit 1
fi
for command in curl tar git python3; do
  if ! command -v "$command" >/dev/null 2>&1; then
    echo "Missing prerequisite: $command" >&2
    exit 1
  fi
done
install_dir="${HOME}/.local/share/flutter"
archive_json="$(mktemp)"
trap 'rm -f "$archive_json"' EXIT
curl --proto '=https' --tlsv1.2 -fsSL \
  https://storage.googleapis.com/flutter_infra_release/releases/releases_linux.json \
  -o "$archive_json"
# Never silently install an x64 archive inside ARM64 PRoot.
archive="$(python3 - "$archive_json" <<'PY'
import json, sys
data = json.load(open(sys.argv[1], encoding="utf-8"))
hash_ = data.get("current_release", {}).get("stable")
for release in data.get("releases", []):
    name = release.get("archive", "")
    if release.get("hash") == hash_ and ("arm64" in name or "aarch64" in name):
        print(name)
        break
PY
)"
if [[ -z "$archive" ]]; then
  echo "No official stable Linux ARM64 Flutter archive was found." >&2
  echo "Use the GitHub Actions x64 build fallback; do not install x64 into ARM64 PRoot." >&2
  exit 2
fi
mkdir -p "$(dirname "$install_dir")"
download="$(mktemp)"
trap 'rm -f "$archive_json" "$download"' EXIT
curl --proto '=https' --tlsv1.2 -fL \
  "https://storage.googleapis.com/flutter_infra_release/releases/$archive" \
  -o "$download"
mkdir -p "$install_dir"
tar -xf "$download" -C "$(dirname "$install_dir")"
export PATH="$install_dir/bin:$PATH"
flutter --version
dart --version
flutter doctor -v
