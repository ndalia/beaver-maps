#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
mkdir -p .deps build/classes
jar=.deps/gson-2.11.0.jar
if [ ! -f "$jar" ]; then
  curl --fail --location --max-time 60 https://repo.maven.apache.org/maven2/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar -o "$jar"
fi
expected=57928d6e5a6edeb2abd3770a8f95ba44dce45f3b23b7a9dc2b309c581552a78b
actual=$(shasum -a 256 "$jar" | cut -d ' ' -f 1)
[ "$actual" = "$expected" ] || { echo 'Gson checksum mismatch; remove .deps and retry.' >&2; exit 1; }
find src -name '*.java' > build/sources.txt
javac --release 11 -cp "$jar" -d build/classes @build/sources.txt
