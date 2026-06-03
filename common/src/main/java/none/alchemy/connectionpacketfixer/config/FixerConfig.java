package none.alchemy.connectionpacketfixer.config;

import none.alchemy.connectionpacketfixer.ConnectionPacketFixer;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public final class FixerConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = Paths.get("config", "connectionpacketfixer.json");
    private static volatile Values current;

    private FixerConfig() {
    }

    public static Values get() {
        Values cached = current;
        if (cached != null) {
            return cached;
        }
        synchronized (FixerConfig.class) {
            if (current == null) {
                current = load();
            }
            return current;
        }
    }

    public static void reload() {
        synchronized (FixerConfig.class) {
            current = load();
        }
    }

    private static Values load() {
        Values values = Values.defaults();
        boolean save = false;
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            if (Files.exists(CONFIG_PATH)) {
                try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                    JsonElement parsed = JsonParser.parseReader(reader);
                    if (parsed != null && parsed.isJsonObject()) {
                        values = fromJson(parsed.getAsJsonObject());
                        save = !containsAllKeys(parsed.getAsJsonObject());
                    } else {
                        save = true;
                    }
                }
            } else {
                save = true;
            }
            if (save) {
                write(values);
            }
        } catch (Exception ex) {
            ConnectionPacketFixer.LOG.warn("Unable to load config {}, using defaults", CONFIG_PATH, ex);
            values = Values.defaults();
            try {
                write(values);
            } catch (IOException writeError) {
                ConnectionPacketFixer.LOG.warn("Unable to write default config {}", CONFIG_PATH, writeError);
            }
        }
        return values;
    }

    private static void write(Values values) throws IOException {
        Files.createDirectories(CONFIG_PATH.getParent());
        try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
            GSON.toJson(toJson(values), writer);
        }
    }

    private static boolean containsAllKeys(JsonObject root) {
        return root.has("disableLoginLimits")
            && root.has("disablePacketLimits")
            && root.has("disableChatVerificationDisconnect")
            && root.has("debugPrintMessages")
            && root.has("showFullResourceLocationException")
            && root.has("logintimeout")
            && root.has("disconnectTimeout")
            && root.has("packetHistoryMinutes")
            && root.has("malformedtraffic");
    }

    private static Values fromJson(JsonObject root) {
        Values values = Values.defaults();
        values.disableLoginLimits = boolEntry(root, "disableLoginLimits", values.disableLoginLimits);
        values.disablePacketLimits = boolEntry(root, "disablePacketLimits", values.disablePacketLimits);
        values.disableChatVerificationDisconnect = boolEntry(root, "disableChatVerificationDisconnect", values.disableChatVerificationDisconnect);
        values.debugPrintMessages = boolEntry(root, "debugPrintMessages", values.debugPrintMessages);
        values.showFullResourceLocationException = boolEntry(root, "showFullResourceLocationException", values.showFullResourceLocationException);
        values.loginTimeoutSeconds = intEntry(root, "logintimeout", values.loginTimeoutSeconds);
        values.disconnectTimeoutSeconds = intEntry(root, "disconnectTimeout", values.disconnectTimeoutSeconds);
        values.packetHistoryMinutes = intEntry(root, "packetHistoryMinutes", values.packetHistoryMinutes);

        JsonObject malformed = object(root, "malformedtraffic");
        if (malformed != null) {
            values.enableMalformedTrafficDetection = boolValue(malformed, "enabled", values.enableMalformedTrafficDetection);
            JsonArray proxies = array(malformed, "proxywhitelist");
            if (proxies != null) {
                Set<String> loaded = new LinkedHashSet<>();
                for (JsonElement proxy : proxies) {
                    if (proxy != null && proxy.isJsonPrimitive()) {
                        loaded.add(proxy.getAsString());
                    }
                }
                values.proxyWhitelist = Collections.unmodifiableSet(loaded);
            }
        }
        return values;
    }

    private static JsonObject toJson(Values values) {
        JsonObject root = new JsonObject();
        root.add("disableLoginLimits", entry("Relax login payload limits", "disableLoginLimits", values.disableLoginLimits));
        root.add("disablePacketLimits", entry("Relax play packet compression, chunk, and NBT limits", "disablePacketLimits", values.disablePacketLimits));
        root.add("disableChatVerificationDisconnect", entry("Clientside: prevent signed chat verification failures from disconnecting the client", "disableChatVerificationDisconnect", values.disableChatVerificationDisconnect));
        root.add("debugPrintMessages", entry("Enable extra packet-fixer diagnostics", "debugPrintMessages", values.debugPrintMessages));
        root.add("logintimeout", entry("Login timeout in seconds", "logintimeout", values.loginTimeoutSeconds));
        root.add("disconnectTimeout", entry("In-game read and keepalive timeout in seconds", "disconnectTimeout", values.disconnectTimeoutSeconds));
        root.add("packetHistoryMinutes", entry("Reserved for packet-history compatibility", "packetHistoryMinutes", values.packetHistoryMinutes));
        root.add("showFullResourceLocationException", entry("Reserved for compatibility; no extra resource-location logging is implemented", "showFullResourceLocationException", values.showFullResourceLocationException));

        JsonObject malformed = new JsonObject();
        malformed.addProperty("desc:", "Pre-login malformed traffic detection");
        malformed.addProperty("enabled", values.enableMalformedTrafficDetection);
        JsonArray proxies = new JsonArray();
        for (String proxy : values.proxyWhitelist) {
            proxies.add(proxy);
        }
        malformed.add("proxywhitelist", proxies);
        root.add("malformedtraffic", malformed);
        return root;
    }

    private static JsonObject entry(String description, String key, boolean value) {
        JsonObject object = new JsonObject();
        object.addProperty("desc:", description);
        object.addProperty(key, value);
        return object;
    }

    private static JsonObject entry(String description, String key, int value) {
        JsonObject object = new JsonObject();
        object.addProperty("desc:", description);
        object.addProperty(key, value);
        return object;
    }

    private static boolean boolEntry(JsonObject root, String key, boolean fallback) {
        JsonObject object = object(root, key);
        return object == null ? fallback : boolValue(object, key, fallback);
    }

    private static int intEntry(JsonObject root, String key, int fallback) {
        JsonObject object = object(root, key);
        return object == null ? fallback : intValue(object, key, fallback);
    }

    private static JsonObject object(JsonObject root, String key) {
        JsonElement element = root.get(key);
        return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
    }

    private static JsonArray array(JsonObject root, String key) {
        JsonElement element = root.get(key);
        return element != null && element.isJsonArray() ? element.getAsJsonArray() : null;
    }

    private static boolean boolValue(JsonObject root, String key, boolean fallback) {
        JsonElement element = root.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsBoolean() : fallback;
    }

    private static int intValue(JsonObject root, String key, int fallback) {
        JsonElement element = root.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsInt() : fallback;
    }

    public static final class Values {
        public boolean disableLoginLimits;
        public boolean disablePacketLimits;
        public boolean disableChatVerificationDisconnect;
        public boolean debugPrintMessages;
        public boolean showFullResourceLocationException;
        public int loginTimeoutSeconds;
        public int disconnectTimeoutSeconds;
        public int packetHistoryMinutes;
        public boolean enableMalformedTrafficDetection;
        public Set<String> proxyWhitelist;

        private static Values defaults() {
            Values values = new Values();
            values.disableLoginLimits = true;
            values.disablePacketLimits = true;
            values.disableChatVerificationDisconnect = true;
            values.debugPrintMessages = false;
            values.showFullResourceLocationException = false;
            values.loginTimeoutSeconds = 120;
            values.disconnectTimeoutSeconds = 60;
            values.packetHistoryMinutes = 5;
            values.enableMalformedTrafficDetection = true;
            values.proxyWhitelist = Collections.emptySet();
            return values;
        }

        public int safeLoginTimeoutTicks() {
            return Math.max(1, loginTimeoutSeconds) * 20;
        }

        public int safeDisconnectTimeoutSeconds() {
            return Math.max(1, disconnectTimeoutSeconds);
        }

        public long keepAlivePendingMillis() {
            return Math.max(1000L, safeDisconnectTimeoutSeconds() * 1000L - 17000L);
        }
    }
}
