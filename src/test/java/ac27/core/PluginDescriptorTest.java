package ac27.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.bukkit.plugin.PluginDescriptionFile;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Catches a broken plugin.yml without starting a server. */
class PluginDescriptorTest {

    private static PluginDescriptionFile descriptor;

    @BeforeAll
    static void readDescriptor() throws Exception {
        try (var stream = PluginDescriptorTest.class.getResourceAsStream("/plugin.yml")) {
            descriptor = new PluginDescriptionFile(stream);
        }
    }

    @Test
    void mainClassIsThePlugin() {
        assertEquals(AntiCheatPlugin.class.getName(), descriptor.getMain());
    }

    @Test
    void packetEventsLoadsFirst() {
        assertTrue(descriptor.getDepend().contains("packetevents"));
    }

    @Test
    void placeholdersAreFilledIn() {
        assertFalse(descriptor.getVersion().contains("$"));
        assertFalse(String.valueOf(descriptor.getAPIVersion()).contains("$"));
    }
}
