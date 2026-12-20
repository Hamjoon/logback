package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SSLParametersConfiguration_setExcludedProtocols_7_STest {

    @Test
    public void testSetExcludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal comma‑separated list with spaces – should be split and trimmed
        config.setExcludedProtocols("TLSv1, TLSv1.1,TLSv1.2");
        String[] expected = new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" };
        assertArrayEquals(expected, config.getExcludedProtocols(),
                "The excluded protocols should be split and trimmed correctly");

        // Null input – the internal array should become null
        config.setExcludedProtocols(null);
        assertNull(config.getExcludedProtocols(),
                "Setting null should result in a null excludedProtocols array");

        // Empty string – Logback treats this as null (no protocols excluded)
        config.setExcludedProtocols("");
        assertNull(config.getExcludedProtocols(),
                "Setting an empty string should also result in a null excludedProtocols array");
    }
}
