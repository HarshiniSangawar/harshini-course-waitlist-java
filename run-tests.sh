#!/usr/bin/env sh
set -eu
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
OUT="$ROOT/build/classes"
rm -rf "$ROOT/build"
mkdir -p "$OUT"
find "$ROOT/src/main/java" "$ROOT/src/test/java" -name '*.java' -print > "$ROOT/build/sources.txt"
javac --release 17 -d "$OUT" @"$ROOT/build/sources.txt"
java -ea -cp "$OUT" com.assessment.waitlist.CourseEnrollmentServiceTest
