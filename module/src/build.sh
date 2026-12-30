#!/bin/sh
set -eu
cd "$(dirname "$0")"
rustup target add aarch64-unknown-none
mkdir -p ../bin
rustc swipe/main.rs --crate-name lunaswipe --edition 2021 --target aarch64-unknown-none \
  -C opt-level=2 -C panic=abort -C strip=symbols -C link-arg=-zmax-page-size=16384 -o ../bin/lunaswipe
