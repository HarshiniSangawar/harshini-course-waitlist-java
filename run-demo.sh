#!/usr/bin/env sh
set -eu
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
OUT="$ROOT/build/demo-classes"
rm -rf "$OUT" && mkdir -p "$OUT"
find "$ROOT/src/main/java" -name '*.java' -print > "$ROOT/build-demo-sources.txt"
javac --release 17 -d "$OUT" @"$ROOT/build-demo-sources.txt"
java -cp "$OUT" com.assessment.waitlist.Main
