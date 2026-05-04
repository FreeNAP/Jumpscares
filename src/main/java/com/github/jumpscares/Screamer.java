package com.github.jumpscares;

import org.bukkit.entity.Player;

public interface Screamer {

    ScreamerType getType();

    void execute(Player player);

    default boolean isEventBased() {
        return false;
    }
}
