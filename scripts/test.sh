#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
./scripts/build.sh
fetch() {
  filename=$1
  url=$2
  expected=$3
  if [ ! -f "$filename" ]; then
    curl --fail --location --max-time 60 "$url" -o "$filename"
  fi
  actual=$(shasum -a 256 "$filename" | cut -d ' ' -f 1)
  [ "$actual" = "$expected" ] || { echo "Checksum mismatch for $filename" >&2; exit 1; }
}
base=https://repo.maven.apache.org/maven2
fetch .deps/junit.jar "$base/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar" b016ef6b1c3454d6d7c2c88ce081dabf289699686af6622d6e4e2e1b54b4a2fc
fetch .deps/javaparser.jar "$base/com/github/javaparser/javaparser-core/3.6.27/javaparser-core-3.6.27.jar" 1adca087a75b16285bd8cdfe253d75bd69cf5a8c13d935d07564fa096160ac20
fetch .deps/hamcrest.jar "$base/org/hamcrest/hamcrest/2.2/hamcrest-2.2.jar" 5e62846a89f05cd78cd9c1a553f340d002458380c320455dd1f8fc5497a8a1c1
mkdir -p build/test-classes
find tests -name '*.java' > build/test-sources.txt
javac --release 11 -cp 'build/classes:.deps/*' -d build/test-classes @build/test-sources.txt
exec java -jar .deps/junit.jar execute --class-path 'build/classes:build/test-classes:.deps/gson-2.11.0.jar:.deps/javaparser.jar:.deps/hamcrest.jar' --scan-class-path --disable-banner --details=summary
