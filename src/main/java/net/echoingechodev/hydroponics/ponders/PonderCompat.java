package net.echoingechodev.hydroponics.ponders;

import net.createmod.ponder.foundation.PonderIndex;

public class PonderCompat {

    // Need to do this massive waste of a file, to not have the game crash if ponder isn't installed
    public static void register() {
        PonderIndex.addPlugin(new ModPonders());
    }
}
