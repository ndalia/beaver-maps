#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
output=${1:-build-web}
mkdir -p "$output/js" "$output/css" "$output/data"
sed -e "s|'/css/|'./css/|g" -e 's|"/js/|"./js/|g' \
    -e '/js\/map.js/i\
        <script src="./js/demo-map.js"></script>
' map.html > "$output/index.html"
cp js/*.js web/demo-map.js "$output/js/"
cp css/map.css "$output/css/"
for file in buildings waypoints roads; do
  cp "data/caltech/caltech.$file.json" "$output/data/$file.json"
done
