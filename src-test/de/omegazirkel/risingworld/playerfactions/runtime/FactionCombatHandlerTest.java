package de.omegazirkel.risingworld.playerfactions.runtime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;

import org.junit.Test;

import de.omegazirkel.risingworld.playerfactions.Faction;
import de.omegazirkel.risingworld.playerfactions.FactionPvpPreference;
import de.omegazirkel.risingworld.playerfactions.FactionRepository;
import de.omegazirkel.risingworld.playerfactions.FactionRole;
import de.omegazirkel.risingworld.playerfactions.FactionService;
import de.omegazirkel.risingworld.playerfactions.PluginSettings;
import de.omegazirkel.risingworld.tools.PlayerSettings;
import net.risingworld.api.Plugin;
import net.risingworld.api.events.player.PlayerHitPlayerEvent;

public class FactionCombatHandlerTest {
    private static final int ALPHA_LEADER = 10;
    private static final int ALPHA_MEMBER = 20;
    private static final int BETA_LEADER = 30;

    @Test
    public void factionDamageRequiresMutualOptInInBothDirections() throws Exception {
        try (Connection db = DriverManager.getConnection("jdbc:sqlite::memory:")) {
            FactionService factions = factionsWithTwoGroups(db);
            PlayerSettings playerSettings = new PlayerSettings(db);
            FactionPvpPreference preference = new FactionPvpPreference(() -> playerSettings);
            FactionCombatHandler combat = new FactionCombatHandler(factions, preference);
            assertTrue(combat.blocksDamage(ALPHA_LEADER, ALPHA_MEMBER));
            assertTrue(combat.blocksDamage(ALPHA_MEMBER, ALPHA_LEADER));

            for (boolean first : new boolean[] {false, true}) {
                for (boolean second : new boolean[] {false, true}) {
                    preference.setEnabled(ALPHA_LEADER, first);
                    preference.setEnabled(ALPHA_MEMBER, second);
                    assertEquals(!(first && second), combat.blocksDamage(ALPHA_LEADER, ALPHA_MEMBER));
                    assertEquals(!(first && second), combat.blocksDamage(ALPHA_MEMBER, ALPHA_LEADER));
                }
            }

            preference.setEnabled(ALPHA_MEMBER, false);
            assertTrue(combat.blocksDamage(ALPHA_LEADER, ALPHA_MEMBER));
            preference.setEnabled(ALPHA_MEMBER, true);
            preference.setEnabled(ALPHA_LEADER, false);
            assertTrue(combat.blocksDamage(ALPHA_MEMBER, ALPHA_LEADER));
        }
    }

    @Test
    public void damageRuleUsesCurrentFactionMembership() throws Exception {
        try (Connection db = DriverManager.getConnection("jdbc:sqlite::memory:")) {
            FactionService factions = factionsWithTwoGroups(db);
            FactionRepository repository = new FactionRepository(db);
            FactionCombatHandler combat = new FactionCombatHandler(factions, new FactionPvpPreference(() -> null));

            assertTrue(combat.blocksDamage(ALPHA_LEADER, ALPHA_MEMBER));
            assertFalse(combat.blocksDamage(ALPHA_LEADER, BETA_LEADER));
            repository.removeMember(ALPHA_MEMBER);
            assertFalse(combat.blocksDamage(ALPHA_LEADER, ALPHA_MEMBER));
            assertFalse(combat.blocksDamage(ALPHA_MEMBER, ALPHA_LEADER));
            repository.addMember(factions.factionIdFor(BETA_LEADER), ALPHA_MEMBER, FactionRole.MEMBER, 3);
            assertFalse(combat.blocksDamage(ALPHA_LEADER, ALPHA_MEMBER));
            assertTrue(combat.blocksDamage(BETA_LEADER, ALPHA_MEMBER));
        }
    }

    @Test
    public void settingsKeepEachPlayersChoiceAfterReopeningDatabase() throws Exception {
        Path dbFile = Files.createTempFile("faction-pvp-", ".db");
        try {
            String url = "jdbc:sqlite:" + dbFile;
            try (Connection db = DriverManager.getConnection(url)) {
                PlayerSettings playerSettings = new PlayerSettings(db);
                FactionPvpPreference preference = new FactionPvpPreference(() -> playerSettings);
                assertFalse(preference.isEnabled(ALPHA_LEADER));
                preference.setEnabled(ALPHA_LEADER, true);
                preference.setEnabled(ALPHA_MEMBER, true);
                preference.setEnabled(ALPHA_MEMBER, false);
            }
            try (Connection db = DriverManager.getConnection(url)) {
                PlayerSettings playerSettings = new PlayerSettings(db);
                FactionPvpPreference preference = new FactionPvpPreference(() -> playerSettings);
                assertTrue(preference.isEnabled(ALPHA_LEADER));
                assertFalse(preference.isEnabled(ALPHA_MEMBER));
                assertFalse(preference.isEnabled(BETA_LEADER));
            }
        } finally {
            Files.deleteIfExists(dbFile);
        }
    }

    @Test
    public void leavesHitsAlreadyCancelledByAnExternalRuleCancelled() throws Exception {
        try (Connection db = DriverManager.getConnection("jdbc:sqlite::memory:")) {
            FactionService factions = factionsWithTwoGroups(db);
            PlayerSettings playerSettings = new PlayerSettings(db);
            FactionPvpPreference preference = new FactionPvpPreference(() -> playerSettings);
            preference.setEnabled(ALPHA_LEADER, true);
            preference.setEnabled(ALPHA_MEMBER, true);
            FactionCombatHandler combat = new FactionCombatHandler(factions, preference);
            // Cancelled events require no native damage or player data.
            var constructor = PlayerHitPlayerEvent.class.getDeclaredConstructor(long.class);
            constructor.setAccessible(true);
            PlayerHitPlayerEvent event = constructor.newInstance(0L);
            event.setCancelled(true);

            combat.onPlayerHit(event);

            assertTrue(event.isCancelled());
        }
    }

    private static FactionService factionsWithTwoGroups(Connection db) throws Exception {
        FactionRepository repository = new FactionRepository(db);
        repository.initialize();
        Faction alpha = repository.create("Alpha", "alpha", "#FFFFFF", ALPHA_LEADER, "faction:alpha");
        repository.addMember(alpha.id(), ALPHA_MEMBER, FactionRole.MEMBER, 2);
        repository.create("Beta", "beta", "#FFFFFF", BETA_LEADER, "faction:beta");
        var constructor = PluginSettings.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        Plugin plugin = new Plugin() {
            @Override public void onEnable() { }
            @Override public void onDisable() { }
            @Override public String getDescription(String key) { return "FactionCombatTest"; }
            @Override public String getPath() { return ""; }
        };
        return new FactionService(plugin, repository, constructor.newInstance(), null);
    }
}
