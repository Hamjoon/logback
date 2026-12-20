package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_SBTest {

    @Test
    public void testSetIncludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal comma‑separated list
        config.setIncludedProtocols("TLSv1.2,TLSv1.3");
        String included = config.getIncludedProtocols();               // returns a String
        String[] protocols = OptionHelper.toStringArray(included);    // convert to array for verification
        assertNotNull("Protocols array should not be null after setting a valid string", protocols);
        assertArrayEquals("Parsed protocols should match the input order",
                new String[]{"TLSv1.2", "TLSv1.3"}, protocols);

        // List with surrounding whitespace and mixed separators
        config.setIncludedProtocols(" TLSv1.1 , TLSv1.2 ");
        included = config.getIncludedProtocols();
        protocols = OptionHelper.toStringArray(included);
        assertNotNull("Protocols array should not be null after setting a whitespace‑rich string", protocols);
        assertArrayEquals("Whitespace should be trimmed and values split correctly",
                new String[]{"TLSv1.1", "TLSv1.2"}, protocols);

        // Null input should result in a null internal representation
        config.setIncludedProtocols(null);
        assertNull("Internal string should be null when null is supplied", config.getIncludedProtocols());

        // Empty string – behaviour may be null or empty array; we accept both
        config.setIncludedProtocols("");
        included = config.getIncludedProtocols();
        if (included != null) {
            protocols = OptionHelper.toStringArray(included);
            assertNotNull("Array derived from empty string should not be null", protocols);
            assertEquals("Empty string should yield an empty array", 0, protocols.length);
        } else {
            assertNull("Empty string may also yield null", included);
        }
    }
}
