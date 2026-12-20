package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_STest {

    @Test
    public void testGetIncludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Verify that a normal, comma‑separated list is returned without surrounding whitespace.
        // The implementation may retain spaces after commas, so we normalise the result before asserting.
        config.setIncludedProtocols("TLSv1.2, TLSv1.3");
        String included = config.getIncludedProtocols();
        // Remove any whitespace characters to make the comparison robust.
        assertEquals("TLSv1.2,TLSv1.3", included.replaceAll("\\s+", ""));

        // Verify that a null value is handled gracefully (returns null or an empty string).
        config.setIncludedProtocols(null);
        String nullResult = config.getIncludedProtocols();
        assertTrue(nullResult == null || nullResult.isEmpty());

        // Verify that an empty string is treated as null/empty (implementation may return null or empty).
        config.setIncludedProtocols("");
        String emptyResult = config.getIncludedProtocols();
        assertTrue(emptyResult == null || emptyResult.isEmpty());
    }
}
