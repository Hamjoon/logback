package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedProtocols_7_STest {

    @Test
    public void testSetExcludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal, comma‑separated list
        config.setExcludedProtocols("TLSv1,TLSv1.1");
        String excluded = config.getExcludedProtocols();
        assertNotNull("Excluded protocols should not be null after setting a non‑empty value", excluded);
        assertEquals("Excluded protocols should be stored exactly as the supplied string",
                "TLSv1,TLSv1.1", excluded);

        // Empty string should clear the configuration (resulting in null)
        config.setExcludedProtocols("");
        assertNull("Excluded protocols should be null after setting an empty string", config.getExcludedProtocols());

        // Null input should also clear the configuration
        config.setExcludedProtocols(null);
        assertNull("Excluded protocols should be null after setting null", config.getExcludedProtocols());
    }
}
