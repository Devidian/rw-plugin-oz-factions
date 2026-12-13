package de.omegazirkel.risingworld.playerfactions.runtime;

import de.omegazirkel.risingworld.playerfactions.FactionPvpPreference;
import de.omegazirkel.risingworld.playerfactions.FactionService;
import net.risingworld.api.events.player.PlayerHitPlayerEvent;

/** Applies faction friendly-fire protection to attributed melee and ranged hits. */
public final class FactionCombatHandler {
    private final FactionService factions;
    private final FactionPvpPreference preference;

    FactionCombatHandler(FactionService factions, FactionPvpPreference preference) {
        this.factions = factions;
        this.preference = preference;
    }

    public void onPlayerHit(PlayerHitPlayerEvent event) {
        if (!event.isCancelled() && event.getDamage() > 0
                && blocksDamage(event.getPlayer().getDbID(), event.getTargetPlayer().getDbID())) {
            event.setCancelled(true);
        }
    }

    boolean blocksDamage(int attackerDbId, int targetDbId) {
        return factions.sameFaction(attackerDbId, targetDbId)
                && !(preference.isEnabled(attackerDbId) && preference.isEnabled(targetDbId));
    }
}
