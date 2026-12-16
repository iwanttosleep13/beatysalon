#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
src=app/src/main/java/com/example/beatysalon
if command -v javac >/dev/null 2>&1; then
  compile() { javac "$@"; }
else
  compile() { java --module jdk.compiler/com.sun.tools.javac.Main "$@"; }
fi
compile -d "$out" "$src/BookingsUtils.java" "$src/data/BookingRecord.java" "$src/data/TimeSlot.java" "$src/data/SalonService.java" "$src/data/BookingRules.java" tools/DomainSmoke.java
java -cp "$out" DomainSmoke
