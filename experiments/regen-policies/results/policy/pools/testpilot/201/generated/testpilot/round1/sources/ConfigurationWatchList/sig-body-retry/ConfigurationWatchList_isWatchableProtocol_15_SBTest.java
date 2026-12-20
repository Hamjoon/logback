package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationWatchList_isWatchableProtocol_15_SBTest {

    @Test
    public void testIsWatchableProtocol() {
        // Positive cases – known watchable protocols (case‑insensitive)
        assertTrue(ConfigurationWatchList.isWatchableProtocol("file"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("FILE"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("http"));
        assertTrue(ConfigurationWatchList.isWatchableProtocol("HTTPS"));

        // Negative cases – protocols that are not watchable
        assertFalse(ConfigurationWatchList.isWatchableProtocol("ftp"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol(""));
        assertFalse(ConfigurationWatchList.isWatchableProtocol("classpath"));
        assertFalse(ConfigurationWatchList.isWatchableProtocol("jar"));

        // Null input – the method returns false rather than throwing NPE
        assertFalse(ConfigurationWatchList.isWatchableProtocol((String) null));
    }
}
