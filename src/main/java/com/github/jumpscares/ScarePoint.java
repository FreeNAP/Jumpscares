package com.github.jumpscares;

import org.bukkit.Location;

public class ScarePoint {

    public enum Mode {
        ENTER,   // Trigger when entering radius
        STAY     // Trigger while staying in radius
    }

    private final int id;
    private final Location location;
    private final ScreamerType screamerType;
    private final double radius;
    private final Mode mode;

    public ScarePoint(int id, Location location, ScreamerType screamerType, double radius, Mode mode) {
        this.id = id;
        this.location = location;
        this.screamerType = screamerType;
        this.radius = radius;
        this.mode = mode;
    }

    public int getId() { return id; }
    public Location getLocation() { return location; }
    public ScreamerType getScreamerType() { return screamerType; }
    public double getRadius() { return radius; }
    public Mode getMode() { return mode; }

    public boolean isInRange(Location playerLoc) {
        if (!location.getWorld().equals(playerLoc.getWorld())) return false;
        return location.distanceSquared(playerLoc) <= radius * radius;
    }
}
