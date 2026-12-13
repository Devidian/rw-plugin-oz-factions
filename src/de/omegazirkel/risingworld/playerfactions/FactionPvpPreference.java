package de.omegazirkel.risingworld.playerfactions;

import java.util.function.Supplier;

import de.omegazirkel.risingworld.PlayerFactions;
import de.omegazirkel.risingworld.tools.PlayerSettings;

/** Stores a player's opt-in in the shared world-local settings database. */
public final class FactionPvpPreference {
    private static final String KEY = "oz.playerfactions.factionPvp";

    private final Supplier<PlayerSettings> settings;

    public FactionPvpPreference(Supplier<PlayerSettings> settings) {
        this.settings = settings;
    }

    public boolean isEnabled(int playerDbId) {
        try {
            PlayerSettings store = settings.get();
            return store != null && store.getBoolean(playerDbId, KEY).orElse(false);
        } catch (RuntimeException ex) {
            PlayerFactions.logger().warn("Could not read the Faction PvP preference: " + ex.getMessage());
            return false;
        }
    }

    public void setEnabled(int playerDbId, boolean enabled) {
        PlayerSettings store = settings.get();
        if (store != null) {
            store.setBoolean(playerDbId, KEY, enabled);
        }
    }
}
