#!/usr/bin/env bash
set -euo pipefail

sdk_root=${1:?Indica el directorio de instalación del Android SDK}
mode=${2:-build}
scratch=$(mktemp -d)
trap 'rm -rf "$scratch"' EXIT

install_archive() {
  local archive=$1 checksum=$2 folder=$3 destination=$4
  if [[ -d "$sdk_root/$destination" ]]; then
    return
  fi
  curl --fail --silent --show-error --location --retry 3 \
    "https://dl.google.com/android/repository/$archive" -o "$scratch/$archive"
  printf '%s  %s\n' "$checksum" "$scratch/$archive" | sha256sum --check
  unzip -q "$scratch/$archive" -d "$scratch"
  mkdir -p "$(dirname "$sdk_root/$destination")"
  mv "$scratch/$folder" "$sdk_root/$destination"
}

install_archive platform-35_r02.zip \
  0988cacad01b38a18a47bac14a0695f246bc76c1b06c0eeb8eb0dc825ab0c8e0 \
  android-35 platforms/android-35
install_archive build-tools_r35_linux.zip \
  bd3a4966912eb8b30ed0d00b0cda6b6543b949d5ffe00bea54c04c81e1561d88 \
  android-15 build-tools/35.0.0

if [[ "$mode" == emulator ]]; then
  install_archive commandlinetools-linux-11076708_latest.zip \
    2d2d50857e4eb553af5a6dc3ad507a17adf43d115264b1afc116f95c92e5e258 \
    cmdline-tools cmdline-tools/latest
  install_archive platform-tools_r37.0.3-linux.zip \
    214548146cadb2ca3508143d8a1d4be4c59de5bb837253e3ede89ed74cf450d1 \
    platform-tools platform-tools
fi
