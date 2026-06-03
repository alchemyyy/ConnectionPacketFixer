package none.alchemy.connectionpacketfixer.fabric;

import none.alchemy.connectionpacketfixer.ConnectionPacketFixer;
import net.fabricmc.api.ModInitializer;

public final class ConnectionPacketFixerFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ConnectionPacketFixer.init();
    }
}
