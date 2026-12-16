# BeaverMaps

A map and route finder built for **Caltech CS 2, Introduction to Programming Methods (Winter 2021)**. Search for places, find nearby buildings, or trace a route between two locations on the Pasadena course map.

**[Open the live map](https://ndalia.github.io/beaver-maps/)**

The browser edition runs search and routing on the bundled Caltech campus map. Try a route from **Millikan Library** to **Dabney Hall**. The Java server below uses the wider Pasadena dataset.

![Route from Millikan Library to Dabney Hall](docs/route.png)

## Run locally

Install JDK 11 or newer, `curl`, and `shasum`. Start the server from the checkout:

```sh
./scripts/run.sh
```

Open <http://127.0.0.1:8001>. The script downloads a checksum-pinned Gson JAR and compiles the Java source. The browser needs network access for its frontend libraries and OpenStreetMap tiles.

To try a route, choose **Route**, select **Millikan Library** and **Dabney Hall** from autocomplete, and click **Find Route**.

## Implementation

The project uses a trie for autocomplete, depth-first traversal for nearby searches, and Dijkstra's algorithm with a four-way min heap for routing. See `BeaverMapsGraph.java` and `MapsAutoCompleter.java`. Run `./scripts/test.sh` to execute the 45 archived course tests.

## Build the browser edition

Run `./scripts/build-web.sh` to assemble the static site in `build-web/`. GitHub Pages serves those files from the `gh-pages` branch.

## Credits

The archived Project 07 commits credit Neha Dalia, Ethan Ordentlich, and Pranav Patil. The frontend scaffold, fixtures, and archived tests retain their course provenance. Map display uses Leaflet and [OpenStreetMap contributors](https://www.openstreetmap.org/copyright).
