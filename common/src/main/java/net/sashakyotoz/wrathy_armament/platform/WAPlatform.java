package net.sashakyotoz.wrathy_armament.platform;

import net.lcc.sollib.platform.Services;

public final class WAPlatform {
    public static final IWAPlatform INSTANCE = Services.load(IWAPlatform.class);

    private WAPlatform() {
    }
}
