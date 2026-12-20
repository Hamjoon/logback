package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationWatchList_isWatchableProtocol_15_SBDTest {

    @Test
    public void testIsWatchableProtocol() {
        // Known watchable protocols (as defined in ConfigurationWatchList)
        assertTrue(ConfigurationWatchList.isWatchableProtocol("file"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("FILE")); // case‑insensitive
        assertTrue(ConfigurationWatchList.isWatchableProtocol("jar"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("JAR")); // case‑insensitive

        // Non‑watchable protocols should return false
        assertFalse(ConfigurationWatchList.isWatchableProtocol("http"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol("https"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol("ftp"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol(""));      // empty string
        assertFalse(ConfigurationWatchList.isWatchableProtocol(null));    // null should be handled gracefully
    }
}
