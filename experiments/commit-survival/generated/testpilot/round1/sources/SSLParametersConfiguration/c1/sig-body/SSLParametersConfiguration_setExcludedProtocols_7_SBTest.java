package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedProtocols_7_SBTest {

    @Test
    public void testSetExcludedProtocols() throws Exception {
        // Create the configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Access the private field 'excludedProtocols' via reflection
        java.lang.reflect.Field excludedField = SSLParametersConfiguration.class
                .getDeclaredField("excludedProtocols");
        excludedField.setAccessible(true);

        // 1. Verify the initial state is null
        assertNull("Initially excludedProtocols should be null", excludedField.get(config));

        // 2. Set a non‑empty protocol list and verify the field is updated
        String protocols = "TLSv1,TLSv1.1";
        config.setExcludedProtocols(protocols);
        assertEquals("excludedProtocols should be set to the provided value",
                protocols, excludedField.get(config));

        // 3. Set an empty string and verify the field reflects it
        config.setExcludedProtocols("");
        assertEquals("excludedProtocols should reflect an empty string when set",
                "", excludedField.get(config));

        // 4. Set null (the method accepts null) and verify the field becomes null again
        config.setExcludedProtocols(null);
        assertNull("excludedProtocols should be null after setting null",
                excludedField.get(config));
    }
}
