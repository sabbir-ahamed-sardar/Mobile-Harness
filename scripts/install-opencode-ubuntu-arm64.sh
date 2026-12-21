#!/usr/bin/env bash
# Install OpenCode inside the app's Ubuntu ARM64 PRoot runtime.
# This is an installer building block; it is not yet wired to the Android UI.
set -Eeuo pipefail

if [[ "$(uname -m)" != "aarch64" ]]; then
  echo "This installer targets Ubuntu ARM64 (aarch64)." >&2
  exit 1
fi
if ! command -v npm >/dev/null 2>&1; then
  echo "npm is required; install the shared Core runtime first." >&2
  exit 1
fi

prefix="${HOME}/.local"
mkdir -p "${prefix}/bin"
npm install --global --prefix "${prefix}" opencode-ai@latest
binary="${prefix}/bin/opencode"
if [[ ! -x "${binary}" ]]; then
  echo "OpenCode executable missing after installation." >&2
  exit 1
fi
"${binary}" --version
echo "OpenCode installed at ${binary}"
