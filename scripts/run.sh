#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
./scripts/build.sh
exec java -cp 'build/classes:.deps/gson-2.11.0.jar' edu.caltech.cs2.project07.BeaverMaps
