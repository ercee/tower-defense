package edu.akdenizcse5051.towerdefense.core.model;

import java.util.List;

/** Fixed enemy route defined by ordered waypoints. */
public final class Path {

    private final List<Position> waypoints;
    private final double[] cumulative;

    public Path(List<Position> waypoints) {
        if (waypoints == null || waypoints.size() < 2) {
            throw new IllegalArgumentException("Path needs at least 2 waypoints");
        }
        this.waypoints = List.copyOf(waypoints);
        this.cumulative = new double[this.waypoints.size()];
        for (int i = 1; i < cumulative.length; i++) {
            cumulative[i] = cumulative[i - 1]
                    + this.waypoints.get(i - 1).distanceTo(this.waypoints.get(i));
        }
    }

    public List<Position> waypoints() {
        return waypoints;
    }

    public double length() {
        return cumulative[cumulative.length - 1];
    }

    /** Whether the point lies within the tolerance of any path segment. */
    public boolean isNear(Position point, double tolerance) {
        for (int i = 1; i < waypoints.size(); i++) {
            if (distanceToSegment(point, waypoints.get(i - 1), waypoints.get(i)) <= tolerance) {
                return true;
            }
        }
        return false;
    }

    private static double distanceToSegment(Position p, Position a, Position b) {
        double dx = b.x() - a.x();
        double dy = b.y() - a.y();
        double lengthSquared = dx * dx + dy * dy;
        double t = lengthSquared == 0
                ? 0
                : ((p.x() - a.x()) * dx + (p.y() - a.y()) * dy) / lengthSquared;
        t = Math.max(0, Math.min(1, t));
        return p.distanceTo(new Position(a.x() + t * dx, a.y() + t * dy));
    }

    /** Point at the given travelled distance, clamped to the path ends. */
    public Position positionAt(double distance) {
        if (distance <= 0) {
            return waypoints.get(0);
        }
        if (distance >= length()) {
            return waypoints.get(waypoints.size() - 1);
        }
        int i = 1;
        while (cumulative[i] < distance) {
            i++;
        }
        Position from = waypoints.get(i - 1);
        Position to = waypoints.get(i);
        double t = (distance - cumulative[i - 1]) / (cumulative[i] - cumulative[i - 1]);
        return new Position(from.x() + (to.x() - from.x()) * t,
                from.y() + (to.y() - from.y()) * t);
    }
}
