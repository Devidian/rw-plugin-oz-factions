package de.omegazirkel.risingworld.playerfactions.ui;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class FactionPickerTest {
    @Test public void opensWithCurrentOpaqueColor() {
        assertEquals(0x00E9E6FF, FactionOverlay.colorInt("#00E9E6"));
        assertEquals(0xAB1200FF, FactionOverlay.colorInt("#AB1200"));
        assertEquals("#AB1200", FactionOverlay.colorCodeFromPickerValue(FactionOverlay.colorInt("#AB1200")));
    }
}
