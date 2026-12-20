package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setExcludedCipherSuites(String)}.
 */
public class SSLParametersConfiguration_setExcludedCipherSuites_11_SBDTest {

    @Test
    public void testSetExcludedCipherSuites() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Normal comma‑separated list with whitespace
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setExcludedCipherSuites(cipherList);

        Field field = SSLParametersConfiguration.class.getDeclaredField("excludedCipherSuites");
        field.setAccessible(true);
        Object rawValue = field.get(config);
        assertNotNull("excludedCipherSuites should not be null after setting a non‑null value", rawValue);
        assertTrue("excludedCipherSuites should be a String[]", rawValue instanceof String[]);
        String[] suites = (String[]) rawValue;
        assertEquals("There should be exactly two cipher suites parsed", 2, suites.length);
        assertEquals("First cipher suite should be trimmed correctly",
                "TLS_RSA_WITH_AES_128_CBC_SHA", suites[0].trim());
        assertEquals("Second cipher suite should be trimmed correctly",
                "TLS_RSA_WITH_AES_256_CBC_SHA", suites[1].trim());

        // 2. Null input should clear the configuration
        config.setExcludedCipherSuites(null);
        rawValue = field.get(config);
        assertNull("excludedCipherSuites should be null after setting null", rawValue);
    }
}
