package none.alchemy.connectionpacketfixer.neoforge;

import none.alchemy.connectionpacketfixer.ConnectionPacketFixer;
import net.neoforged.fml.common.Mod;

@Mod(ConnectionPacketFixer.MOD_ID)
public final class ConnectionPacketFixerNeoForge {
    public ConnectionPacketFixerNeoForge() {
        ConnectionPacketFixer.init();
    }
}
