package none.alchemy.connectionpacketfixer.forge;

import none.alchemy.connectionpacketfixer.ConnectionPacketFixer;
import net.minecraftforge.fml.common.Mod;

@Mod(ConnectionPacketFixer.MOD_ID)
public final class ConnectionPacketFixerForge {
    public ConnectionPacketFixerForge() {
        ConnectionPacketFixer.init();
    }
}
