package none.alchemy.connectionpacketfixer;

import none.alchemy.connectionpacketfixer.config.FixerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ConnectionPacketFixer {
    public static final String MOD_ID = "connectionpacketfixer";
    public static final String MOD_NAME = "Connection Packet Fixer";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);

    private static volatile boolean initialized;

    private ConnectionPacketFixer() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        FixerConfig.get();
        LOG.info("{} initialized", MOD_NAME);
    }
}
