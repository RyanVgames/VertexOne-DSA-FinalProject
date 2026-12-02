package Structures;

import Models.Location;
import Models.RouteEdge;
import Models.SystemSettings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class Graph {
    private Map<String, Location> locations;
    private Map<String, List<RouteEdge>> adjacencyList;

    public Graph() {
        this.locations = new HashMap<>();
        this.adjacencyList = new HashMap<>();
    }

    public Map<String, Location> getLocations() {
        return locations;
    }

    public void setLocations(Map<String, Location> locations) {
        this.locations = (locations != null) ? locations : new HashMap<>();
    }

    public Map<String, List<RouteEdge>> getAdjacencyList() {
        return adjacencyList;
    }

    public void setAdjacencyList(Map<String, List<RouteEdge>> adjacencyList) {
        this.adjacencyList = (adjacencyList != null) ? adjacencyList : new HashMap<>();
    }

    public void addLocation(Location location) {
        if (location == null || location.getLocationID() == null) return;
        locations.put(location.getLocationID(), location);
        adjacencyList.putIfAbsent(location.getLocationID(), new ArrayList<>());
    }

    public void addRoute(RouteEdge edge) {
        addRoute(edge, true);
    }

    public void addRoute(RouteEdge edge, boolean bidirectional) {
        if (edge == null || edge.getFromLocationID() == null || edge.getToLocationID() == null) return;

        adjacencyList.putIfAbsent(edge.getFromLocationID(), new ArrayList<>());
        adjacencyList.putIfAbsent(edge.getToLocationID(), new ArrayList<>());

        adjacencyList.get(edge.getFromLocationID()).add(edge);

        if (bidirectional) {
            RouteEdge reverse = new RouteEdge(
                    edge.getToLocationID(),
                    edge.getFromLocationID(),
                    edge.getDistanceKm(),
                    edge.getBaseCost(),
                    edge.getWeight()
            );
            adjacencyList.get(edge.getToLocationID()).add(reverse);
        }
    }

    public List<String> getShortestPath(String startLocationID, String endLocationID) {
        List<String> path = new ArrayList<>();
        if (startLocationID == null || endLocationID == null) return path;
        if (!adjacencyList.containsKey(startLocationID) || !adjacencyList.containsKey(endLocationID)) {
            return path;
        }
        if (startLocationID.equals(endLocationID)) {
            path.add(startLocationID);
            return path;
        }

        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();

        for (String locID : adjacencyList.keySet()) {
            dist.put(locID, Double.POSITIVE_INFINITY);
        }
        dist.put(startLocationID, 0.0);

        PriorityQueue<String> pq = new PriorityQueue<>(Comparator.comparingDouble(dist::get));
        pq.add(startLocationID);

        while (!pq.isEmpty()) {
            String current = pq.poll();
            if (current.equals(endLocationID)) break;

            double currentDist = dist.get(current);
            if (currentDist == Double.POSITIVE_INFINITY) break;

            List<RouteEdge> edges = adjacencyList.getOrDefault(current, Collections.emptyList());
            for (RouteEdge edge : edges) {
                String neighbor = edge.getToLocationID();
                double edgeCost = (edge.getWeight() > 0) ? edge.getWeight() : edge.getDistanceKm();
                double candidateDist = currentDist + edgeCost;

                if (candidateDist < dist.getOrDefault(neighbor, Double.POSITIVE_INFINITY)) {
                    dist.put(neighbor, candidateDist);
                    prev.put(neighbor, current);
                    pq.remove(neighbor);
                    pq.add(neighbor);
                }
            }
        }

        if (!prev.containsKey(endLocationID)) {
            return path;
        }

        String step = endLocationID;
        while (step != null) {
            path.add(step);
            step = prev.get(step);
        }
        Collections.reverse(path);
        return path;
    }

    public double calculateDeliveryFee(String startLocationID, String endLocationID,
                                       double totalWeightKg, SystemSettings settings) {
        if (startLocationID == null || endLocationID == null) return 0.0;
        if (startLocationID.equals(endLocationID)) {
            double perKg = (settings != null) ? settings.getPerKgFee() : 0.0;
            return Math.max(0.0, totalWeightKg) * perKg;
        }

        List<String> path = getShortestPath(startLocationID, endLocationID);
        if (path.size() < 2) {
            return -1.0;
        }

        double totalBaseCost = 0.0;
        double totalDistanceKm = 0.0;

        for (int i = 0; i < path.size() - 1; i++) {
            String from = path.get(i);
            String to = path.get(i + 1);
            RouteEdge bestEdge = findBestEdge(from, to);
            if (bestEdge != null) {
                totalBaseCost += bestEdge.getBaseCost();
                totalDistanceKm += bestEdge.getDistanceKm();
            }
        }

        double ratePerKm = (settings != null) ? settings.getDeliveryRate() : 1.0;
        double perKgFee = (settings != null) ? settings.getPerKgFee() : 0.0;

        return totalBaseCost + (totalDistanceKm * ratePerKm) + (Math.max(0.0, totalWeightKg) * perKgFee);
    }

    private RouteEdge findBestEdge(String from, String to) {
        List<RouteEdge> edges = adjacencyList.getOrDefault(from, Collections.emptyList());
        RouteEdge best = null;
        double bestWeight = Double.POSITIVE_INFINITY;
        for (RouteEdge edge : edges) {
            if (to.equals(edge.getToLocationID())) {
                double w = (edge.getWeight() > 0) ? edge.getWeight() : edge.getDistanceKm();
                if (w < bestWeight) {
                    bestWeight = w;
                    best = edge;
                }
            }
        }
        return best;
    }
}
