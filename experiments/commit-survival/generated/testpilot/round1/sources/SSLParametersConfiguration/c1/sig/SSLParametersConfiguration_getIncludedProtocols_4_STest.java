package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_STest {

    @Test
    public void testGetIncludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Verify that a normal, comma‑separated list is returned without surrounding whitespace
        config.setIncludedProtocols("TLSv1.2, TLSv1.3");
        String included = config.getIncludedProtocols();
        assertEquals("TLSv1.2,TLSv1.3", included);

        // Verify that a null value is handled gracefully (returns null)
        config.setIncludedProtocols(null);
        assertNull(config.getIncludedProtocols());

        // Verify that an empty string is treated as null/empty (implementation returns null)
        config.setIncludedProtocols("");
        assertNull(config.getIncludedProtocols());
    }
}
