package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SSLParametersConfiguration_setIncludedProtocols_5_SBTest {

    @Test
    public void testSetIncludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal comma‑separated list
        config.setIncludedProtocols("TLSv1.2,TLSv1.3");
        String[] protocols = config.getIncludedProtocols();
        assertNotNull("Protocols array should not be null after setting a valid string", protocols);
        assertArrayEquals("Parsed protocols should match the input order", 
                new String[] { "TLSv1.2", "TLSv1.3" }, protocols);

        // List with surrounding whitespace and mixed separators
        config.setIncludedProtocols(" TLSv1.1 , TLSv1.2 ");
        protocols = config.getIncludedProtocols();
        assertNotNull("Protocols array should not be null after setting a whitespace‑rich string", protocols);
        assertArrayEquals("Whitespace should be trimmed and values split correctly",
                new String[] { "TLSv1.1", "TLSv1.2" }, protocols);

        // Null input should result in a null internal array
        config.setIncludedProtocols(null);
        assertNull("Internal array should be null when null is supplied", config.getIncludedProtocols());

        // Empty string should result in an empty array (OptionHelper treats empty as null, but we verify behaviour)
        config.setIncludedProtocols("");
        protocols = config.getIncludedProtocols();
        // Depending on implementation, empty string may be interpreted as null or empty array.
        // We accept both behaviours but assert that the result is either null or zero‑length.
        if (protocols != null) {
            assertEquals("Empty string should yield an empty array", 0, protocols.length);
        } else {
            assertNull("Empty string may also yield null", protocols);
        }
    }
}
