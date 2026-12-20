package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_SDTest {

    /**
     * Helper that mimics the internal splitting logic of {@link SSLParametersConfiguration#setIncludedProtocols(String)}.
     * It converts the comma‑separated string returned by {@code getIncludedProtocols()} into a trimmed array.
     */
    private static String[] toArray(String csv) {
        if (csv == null || csv.isEmpty()) {
            return new String[0];
        }
        String[] raw = csv.split(",");
        String[] result = new String[raw.length];
        int count = 0;
        for (String s : raw) {
            String trimmed = s.trim();
            if (!trimmed.isEmpty()) {
                result[count++] = trimmed;
            }
        }
        // shrink if there were empty entries (e.g. trailing commas)
        if (count == result.length) {
            return result;
        }
        String[] trimmedResult = new String[count];
        System.arraycopy(result, 0, trimmedResult, 0, count);
        return trimmedResult;
    }

    @Test
    public void testSetIncludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Simple comma‑separated list – verify trimming and order
        config.setIncludedProtocols("TLSv1.2, TLSv1.3");
        String includedCsv = config.getIncludedProtocols();
        assertNotNull("Result should not be null", includedCsv);
        String[] included = toArray(includedCsv);
        assertEquals("Should contain two protocols", 2, included.length);
        assertEquals("First protocol should be TLSv1.2", "TLSv1.2", included[0]);
        assertEquals("Second protocol should be TLSv1.3", "TLSv1.3", included[1]);

        // List with irregular spacing – ensure all entries are trimmed correctly
        config.setIncludedProtocols("  TLSv1.1 ,TLSv1.2  ,  TLSv1.3 ");
        includedCsv = config.getIncludedProtocols();
        included = toArray(includedCsv);
        assertArrayEquals("Protocols should be trimmed and in the same order",
                new String[] { "TLSv1.1", "TLSv1.2", "TLSv1.3" }, included);

        // Null input – the configuration should clear the stored value (null)
        config.setIncludedProtocols(null);
        assertNull("Null input should result in a null string", config.getIncludedProtocols());

        // Empty string – should be treated as an empty array (no protocols)
        config.setIncludedProtocols("");
        includedCsv = config.getIncludedProtocols();
        assertNotNull("Empty string should yield a non‑null string", includedCsv);
        included = toArray(includedCsv);
        assertEquals("Empty string should result in zero length array", 0, included.length);
    }
}
