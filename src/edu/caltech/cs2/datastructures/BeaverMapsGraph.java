package edu.caltech.cs2.datastructures;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import edu.caltech.cs2.interfaces.IDeque;
import edu.caltech.cs2.interfaces.IDictionary;
import edu.caltech.cs2.interfaces.IPriorityQueue;
import edu.caltech.cs2.interfaces.ISet;

import java.io.FileReader;
import java.io.IOException;


public class BeaverMapsGraph extends Graph<Long, Double> {
    private IDictionary<Long, Location> ids;
    private ISet<Location> buildings;

    public BeaverMapsGraph() {
        super();
        this.buildings = new ChainingHashSet<>();
        this.ids = new ChainingHashDictionary<>(MoveToFrontDictionary::new);
    }

    /**
     * Reads in buildings, waypoinnts, and roads file into this graph.
     * Populates the ids, buildings, vertices, and edges of the graph
     * @param buildingsFileName the buildings filename
     * @param waypointsFileName the waypoints filename
     * @param roadsFileName the roads filename
     */
    public BeaverMapsGraph(String buildingsFileName, String waypointsFileName, String roadsFileName) {
        this();
        JsonElement bs = fromFile(buildingsFileName);
        for (JsonElement b : bs.getAsJsonArray()) {
            Location loc = new Location(b.getAsJsonObject());
            buildings.add(loc);
            addVertex(loc);
        }

        JsonElement ws = fromFile(waypointsFileName);
        for (JsonElement w : ws.getAsJsonArray()) {
            Location loc = new Location(w.getAsJsonObject());
            addVertex(loc);
        }
        JsonElement rs = fromFile(roadsFileName);
        for (JsonElement r : rs.getAsJsonArray()) {
            JsonArray road = r.getAsJsonArray();
            Long id1 = road.get(0).getAsLong();
            for(int i = 1; i < road.size(); i++){
                Long id2 = road.get(i).getAsLong();
                Double dist = ids.get(id1).getDistance(ids.get(id2).lat, ids.get(id2).lon);
                this.addUndirectedEdge(id1, id2, dist);
                id1 = id2;
            }
        }
    }

    /**
     * Returns a deque of all the locations with the name locName.
     * @param locName the name of the locations to return
     * @return a deque of all location with the name locName
     */
    public IDeque<Location> getLocationByName(String locName) {
        IDeque<Location> locations = new ArrayDeque<>();
        for(Location loc : ids.values()){
            if(loc.name != null && loc.name.equals(locName)){
                locations.add(loc);
            }
        }
        return locations;
    }

    /**
     * Returns the Location object corresponding to the provided id
     * @param id the id of the object to return
     * @return the location identified by id
     */
    public Location getLocationByID(long id) {
        return ids.get(id);
    }

    /**
     * Adds the provided location to this map.
     * @param n the location to add
     * @return true if n is a new location and false otherwise
     */
    public boolean addVertex(Location n) {
        ids.put(n.id, n);
        return addVertex(n.id);
    }

    /**
     * Returns the closest building to the location (lat, lon)
     * @param lat the latitude of the location to search near
     * @param lon the longitute of the location to search near
     * @return the building closest to (lat, lon)
     */
    public Location getClosestBuilding(double lat, double lon) {
        Double minDist = Double.MAX_VALUE;
        Location max = null;
        for(Location loc : buildings){
            Double dist = loc.getDistance(lat, lon);
            if(dist <= minDist){
                max = loc;
                minDist = dist;
            }
        }
        return max;
    }

    /**
     * Returns a set of locations which are reachable along a path that goes no further than `threshold` feet from start
     * @param start the location to search around
     * @param threshold the number of feet in the search radius
     * @return
     */
    public ISet<Location> dfs(Location start, double threshold) {
        IDeque<Location> stack = new ArrayDeque<>();
        ISet<Location> visited = new ChainingHashSet<>();
        stack.addBack(start);
        visited.add(start);
        while (!stack.isEmpty()) {
            Location curr = stack.removeBack();
            for (Long n : neighbors(curr.id)) {
                Location neighbor = ids.get(n);
                if (!visited.contains(neighbor) && start.getDistance(neighbor) < threshold) {
                    stack.addBack(neighbor);
                    visited.add(neighbor);
                }
            }
        }
        return visited;
    }

    /**
     * Returns a list of Locations corresponding to
     * buildings in the current map.
     * @return a list of all building locations
     */
    public ISet<Location> getBuildings() {
        return this.buildings;
    }

    /**
     * Returns a shortest path (i.e., a deque of vertices) between the start
     * and target locations (including the start and target locations).
     * @param start the location to start the path from
     * @param target the location to end the path at
     * @return a shortest path between start and target
     */
    public IDeque<Location> dijkstra(Location start, Location target) {
        IDeque<Location> path = new ArrayDeque<>();
        ISet<Location> visited = new ChainingHashSet<>();

        IDictionary<Long, Long> parent = new ChainingHashDictionary<>(MoveToFrontDictionary::new);
        IDictionary<Long, Double> pqSet = new ChainingHashDictionary<>(MoveToFrontDictionary::new);

        MinFourHeap<Long> pq = new MinFourHeap<>();
        pq.enqueue(new IPriorityQueue.PQElement<>(start.id, 0));
        pqSet.put(start.id, 0.0);
        while (pq.size() != 0) {
            IPriorityQueue.PQElement<Long> el = pq.dequeue();
            Location curr = ids.get(el.data);
            Double dist = el.priority;

            pqSet.remove(curr.id);
            visited.add(curr);

            if (curr.equals(target)) {
                Location loc = target;
                while (loc.id != start.id) {
                    path.addFront(loc);
                    loc = ids.get(parent.get(loc.id));
                }
                path.addFront(loc);
                return path;
            }

            for (Long n : neighbors(curr.id)) {
                Location neighbor = ids.get(n);

                if (!visited.contains(neighbor) &&
                        (!buildings.contains(neighbor) || neighbor.equals(target))) {
                    Double newDist = adjacent(curr.id, n) + dist;
                    if (pqSet.containsKey(neighbor.id)) {
                        if (pqSet.get(neighbor.id) > newDist) {
                            pqSet.put(neighbor.id, newDist);
                            pq.decreaseKey(new IPriorityQueue.PQElement<>(neighbor.id, newDist));
                            parent.put(neighbor.id, curr.id);
                        }
                    } else {
                        pq.enqueue(new IPriorityQueue.PQElement<>(neighbor.id, newDist));
                        pqSet.put(neighbor.id, newDist);
                        parent.put(neighbor.id, curr.id);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Returns a JsonElement corresponding to the data in the file
     * with the filename filename
     * @param filename the name of the file to return the data from
     * @return the JSON data from filename
     */
    private static JsonElement fromFile(String filename) {
        try (FileReader reader = new FileReader(filename)) {
            return JsonParser.parseReader(reader);
        } catch (IOException e) {
            return null;
        }
    }
}
