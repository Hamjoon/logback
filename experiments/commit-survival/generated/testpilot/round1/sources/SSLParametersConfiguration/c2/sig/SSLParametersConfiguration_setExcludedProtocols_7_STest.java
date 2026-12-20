package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedProtocols_7_STest {

    @Test
    public void testSetExcludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal comma‑separated list with spaces – should be split and trimmed
        config.setExcludedProtocols("TLSv1, TLSv1.1,TLSv1.2");
        String[] expected = new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" };
        assertArrayEquals("The excluded protocols should be split and trimmed correctly",
                expected, config.getExcludedProtocols());

        // Null input – the internal array should become null
        config.setExcludedProtocols(null);
        assertNull("Setting null should result in a null excludedProtocols array",
                config.getExcludedProtocols());

        // Empty string – Logback treats this as null (no protocols excluded)
        config.setExcludedProtocols("");
        assertNull("Setting an empty string should also result in a null excludedProtocols array",
                config.getExcludedProtocols());
    }
}
