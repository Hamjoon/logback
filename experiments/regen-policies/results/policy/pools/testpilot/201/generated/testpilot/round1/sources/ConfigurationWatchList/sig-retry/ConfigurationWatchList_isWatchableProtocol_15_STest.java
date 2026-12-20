package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigurationWatchList_isWatchableProtocol_15_STest {

    @Test
    public void testIsWatchableProtocol() {
        // Positive cases – protocols that are considered watchable
        assertTrue("Protocol \"file\" should be watchable", ConfigurationWatchList.isWatchableProtocol("file"));
        assertTrue("Protocol \"jar\" should be watchable", ConfigurationWatchList.isWatchableProtocol("jar"));

        // Negative cases – null, empty or non‑watchable protocols
        // Cast null to String to disambiguate the overloaded method call
        assertFalse("Null protocol should not be watchable", ConfigurationWatchList.isWatchableProtocol((String) null));
        assertFalse("Empty protocol should not be watchable", ConfigurationWatchList.isWatchableProtocol(""));
        assertFalse("Protocol \"http\" should not be watchable", ConfigurationWatchList.isWatchableProtocol("http"));
        assertFalse("Protocol \"ftp\" should not be watchable", ConfigurationWatchList.isWatchableProtocol("ftp"));
        assertFalse("Protocol \"classpath\" should not be watchable", ConfigurationWatchList.isWatchableProtocol("classpath"));
    }
}
