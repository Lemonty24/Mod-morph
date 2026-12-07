#!/usr/bin/env bash
# Build 3 jar: Minecraft 26.1.x, 26.2, 26.3  ->  folder dist/
set -e
mkdir -p dist
build() { # <mc_version> <fabric_api> <mc_range> <label>
  ./gradlew clean build -Pminecraft_version="$1" -Pfabric_version="$2" -Pmc_range="$3" -Pmod_version="1.0.0+mc$4"
  cp build/libs/morphx-1.0.0+mc$4.jar dist/
}
build 26.1.2 0.155.2+26.1.2 "~26.1" 26.1
build 26.2   0.161.0+26.2   "~26.2" 26.2
build 26.3   0.165.0+26.3   "~26.3" 26.3
echo "Selesai. Lihat folder dist/"
