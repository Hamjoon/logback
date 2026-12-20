package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationWatchList_isWatchableProtocol_15_SDTest {

    @Test
    public void testIsWatchableProtocol() {
        // Protocols that should be considered watchable according to Logback's implementation
        String[] watchable = {"file", "jar"};
        for (String protocol : watchable) {
            assertTrue("Protocol '" + protocol + "' should be watchable",
                       ConfigurationWatchList.isWatchableProtocol(protocol));
        }

        // Null, empty and non‑watchable protocols must return false
        // Cast null to String to avoid ambiguity with the overload that accepts URL
        assertFalse("null protocol should not be watchable",
                    ConfigurationWatchList.isWatchableProtocol((String) null));
        assertFalse("empty protocol should not be watchable",
                    ConfigurationWatchList.isWatchableProtocol(""));

        String[] nonWatchable = {"http", "https", "ftp", "sftp", "classpath", "zip"};
        for (String protocol : nonWatchable) {
            assertFalse("Protocol '" + protocol + "' should not be watchable",
                        ConfigurationWatchList.isWatchableProtocol(protocol));
        }

        // Case‑sensitivity check – the method expects lower‑case protocol names
        assertFalse("Upper‑case 'FILE' should not be considered watchable",
                    ConfigurationWatchList.isWatchableProtocol("FILE"));
    }
}
