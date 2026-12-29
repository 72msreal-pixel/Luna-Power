#!/bin/sh
set -eu
cd "$(dirname "$0")"

ndk=${ANDROID_NDK_LATEST_HOME:-${ANDROID_NDK_HOME:?}}
bin=$ndk/toolchains/llvm/prebuilt/linux-x86_64/bin
export RUSTFLAGS="-C link-arg=-Wl,-z,max-page-size=16384"

build() {
    rustup target add "$1"
    env "CARGO_TARGET_$(echo "$1" | tr 'a-z-' 'A-Z_')_LINKER=$bin/$3" cargo build --release --target "$1"
    install -D "target/$1/release/libluna.so" "../app/src/main/jniLibs/$2/libluna.so"
}

build aarch64-linux-android arm64-v8a aarch64-linux-android26-clang
build armv7-linux-androideabi armeabi-v7a armv7a-linux-androideabi26-clang
