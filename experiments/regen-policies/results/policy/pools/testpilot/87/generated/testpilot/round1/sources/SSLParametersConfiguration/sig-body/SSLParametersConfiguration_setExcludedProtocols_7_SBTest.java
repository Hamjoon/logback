package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setExcludedProtocols_7_SBTest {

    @Test
    public void testSetExcludedProtocols() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Helper to read the private field 'excludedProtocols'
        java.util.function.Function<String, String> readField = (fieldName) -> {
            try {
                Field f = SSLParametersConfiguration.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                return (String) f.get(config);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // Initially the field should be null
        assertNull("excludedProtocols should start as null", readField.apply("excludedProtocols"));

        // Set a non‑null value and verify
        String protocols = "TLSv1,TLSv1.1";
        config.setExcludedProtocols(protocols);
        assertEquals("excludedProtocols should be set to the provided string",
                protocols, readField.apply("excludedProtocols"));

        // Set null and verify the field is cleared
        config.setExcludedProtocols(null);
        assertNull("excludedProtocols should be null after setting null",
                readField.apply("excludedProtocols"));
    }
}
