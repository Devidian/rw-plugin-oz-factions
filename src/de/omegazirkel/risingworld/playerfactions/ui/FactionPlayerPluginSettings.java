package de.omegazirkel.risingworld.playerfactions.ui;

import de.omegazirkel.risingworld.OZTools;
import de.omegazirkel.risingworld.playerfactions.FactionPvpPreference;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.ui.BasePlayerPluginSettingsPanel;
import de.omegazirkel.risingworld.tools.ui.InventoryOverlayPanel;
import de.omegazirkel.risingworld.tools.ui.OZUIElement;
import de.omegazirkel.risingworld.tools.ui.PlayerPluginSettings;
import de.omegazirkel.risingworld.tools.ui.PluginShortcutVisibility;
import net.risingworld.api.objects.Player;

public class FactionPlayerPluginSettings extends PlayerPluginSettings {
    private final FactionPvpPreference factionPvp;

    public FactionPlayerPluginSettings(String pluginLabel, String pluginVersion, FactionPvpPreference factionPvp) {
        this.pluginLabel = pluginLabel;
        this.pluginVersion = pluginVersion;
        this.factionPvp = factionPvp;
    }

    public boolean shortcutVisible(Player player) {
        return player == null || OZTools.playerSettings() == null
                || OZTools.playerSettings().getBoolean(player.getDbID(),
                        PluginShortcutVisibility.playerSettingKey(pluginLabel)).orElse(true);
    }

    @Override
    public BasePlayerPluginSettingsPanel createPlayerPluginSettingsUIElement(Player uiPlayer) {
        return new BasePlayerPluginSettingsPanel(uiPlayer, pluginLabel) {

            @Override
            protected void redrawContent() {
                flexWrapper.removeAllChilds();
                OZUIElement setting = defaultSettingsContainer();
                setting.addChild(defaultSettingsLabel(I18n.getInstance(pluginLabel)
                        .get("tc.shortcut.visible", uiPlayer)));
                setting.addChild(switchButtons(uiPlayer, shortcutVisible(uiPlayer), event -> {
                    if (OZTools.playerSettings() != null) {
                        OZTools.playerSettings().setBoolean(uiPlayer.getDbID(),
                                PluginShortcutVisibility.playerSettingKey(pluginLabel), !shortcutVisible(uiPlayer));
                    }
                    InventoryOverlayPanel.refreshAllVisible();
                    redrawContent();
                }));
                flexWrapper.addChild(setting);

                int playerDbId = uiPlayer.getDbID();
                boolean pvpEnabled = factionPvp.isEnabled(playerDbId);
                I18n translation = I18n.getInstance(pluginLabel);
                OZUIElement pvpSetting = defaultSettingsContainer();
                pvpSetting.addChild(defaultSettingsLabel(translation.get("tc.setting.faction_pvp", uiPlayer)));
                pvpSetting.addChild(switchButtons(uiPlayer, pvpEnabled, event -> {
                    factionPvp.setEnabled(playerDbId, !pvpEnabled);
                    redrawContent();
                }));
                flexWrapper.addChild(pvpSetting);
            }

        };
    }

}
