#!/usr/bin/env bash
# Run inside the app's Ubuntu ARM64 PRoot environment.
set -Eeuo pipefail
if [[ "$(uname -m)" != "aarch64" ]]; then
  echo "Rust setup requires an ARM64 Ubuntu guest." >&2
  exit 1
fi
if ! command -v curl >/dev/null 2>&1; then
  echo "curl is required to download rustup." >&2
  exit 1
fi
export RUSTUP_HOME="${RUSTUP_HOME:-$HOME/.rustup}"
export CARGO_HOME="${CARGO_HOME:-$HOME/.cargo}"
curl --proto '=https' --tlsv1.2 -fsSL https://sh.rustup.rs |
  sh -s -- -y --profile default --default-toolchain stable
export PATH="$CARGO_HOME/bin:$PATH"
rustup component add rustfmt clippy rust-analyzer
rustc --version
cargo --version
rustfmt --version
cargo clippy --version
rust-analyzer --version
