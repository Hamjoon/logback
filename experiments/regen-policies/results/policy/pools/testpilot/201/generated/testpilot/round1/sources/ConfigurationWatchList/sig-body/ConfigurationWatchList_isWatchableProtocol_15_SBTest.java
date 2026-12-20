package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.MD5Util;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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

        // Null input – the implementation uses equalsIgnoreCase, which throws NPE
        try {
            ConfigurationWatchList.isWatchableProtocol(null);
            fail("Expected NullPointerException when protocolStr is null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
