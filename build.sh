#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build
find . -maxdepth 1 -name '*.java' > sources.txt
javac --release 11 -d build @sources.txt
cp agrilink-logo.png build/
jar cfe AgriLink.jar Main -C build .
rm sources.txt
