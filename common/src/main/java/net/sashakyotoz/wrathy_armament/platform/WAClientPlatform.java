package net.sashakyotoz.wrathy_armament.platform;

import net.lcc.sollib.platform.Services;

public final class WAClientPlatform {
    public static final IWAClientPlatform INSTANCE = Services.load(IWAClientPlatform.class);

    private WAClientPlatform() {
    }
}
