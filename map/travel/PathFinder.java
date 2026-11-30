package map.travel;

import exception.NoRouteException;
import map.Link;
import map.Terrain;
import map.place.Place;
import person.Person;
import person.Trait;

import java.util.*;

public final class PathFinder {

    private record Node(Place place, double cost) implements Comparable<Node> {
        @Override
        public int compareTo(Node other) {
            return Double.compare(this.cost, other.cost);
        }
    }

    private PathFinder() {}

    public static List<Link> findPath(Place start, Place goal, Movable mover) throws NoRouteException {
        if (start == null || goal == null || mover == null) {
            throw new IllegalArgumentException("Аргументы поиска пути не могут быть null");
        }
        if (start.equals(goal)) {
            return new ArrayList<>();
        }

        Map<Place, Double> bestCost = new HashMap<>();
        Map<Place, Link> cameFrom = new HashMap<>();
        
        PriorityQueue<Node> queue = new PriorityQueue<>();

        bestCost.put(start, 0.0);
        queue.add(new Node(start, 0.0));

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            Place currentPlace = current.place();

            if (current.cost() > bestCost.get(currentPlace)) {
                continue;
            }

            if (currentPlace.equals(goal)) {
                return reconstructPath(cameFrom, goal);
            }

            for (Link link : currentPlace.getLinks()) {
                Place next = link.to();
                double newCost = current.cost() + calculateCost(link, mover);

                double oldCost = bestCost.containsKey(next) ? bestCost.get(next) : Double.MAX_VALUE;

                if (newCost < oldCost) {
                    bestCost.put(next, newCost);
                    cameFrom.put(next, link);
                    queue.add(new Node(next, newCost));
                }
            }
        }

        throw new NoRouteException("Путь от " + start + " до " + goal + " не найден");
    }

    private static double calculateCost(Link link, Movable mover) {
        double cost = link.ticks();

        if (mover instanceof Person person) {
            Terrain terrain = link.type();
            Set<Trait> traits = person.getTraits();
            double multiplier = 1.0;

            switch (terrain) {
                case OCEAN:
                    multiplier = (traits.contains(Trait.SEAFAN)) ? 0.5 : 5;
                    break;
                case MOUNTAIN_ROAD:
                    multiplier = (traits.contains(Trait.CAUTIOUS)) ? 4 : 1.5;
                    break;
                default:
                    break;
            }

            cost *= multiplier;
        }

        return cost;
    }


    private static List<Link> reconstructPath(Map<Place, Link> cameFrom, Place goal) {
        List<Link> path = new ArrayList<>();
        Place current = goal;

        while (cameFrom.containsKey(current)) {
            Link step = cameFrom.get(current);
            path.add(step);
            current = step.from();
        }

        Collections.reverse(path);
        return path;
    }
}
