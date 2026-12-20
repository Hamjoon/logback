package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setExcludedCipherSuites(String)}.
 * The test verifies that the internal {@code excludedCipherSuites} field is
 * correctly updated for both a normal value and a {@code null} value.
 */
public class SSLParametersConfiguration_setExcludedCipherSuites_11_SBTest {

    @Test
    public void testSetExcludedCipherSuites() throws Exception {
        // Arrange
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Act – set a non‑null comma‑separated list
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        cfg.setExcludedCipherSuites(cipherList);

        // Assert – the private field must contain exactly the string we passed
        Field excludedField = SSLParametersConfiguration.class.getDeclaredField("excludedCipherSuites");
        excludedField.setAccessible(true);
        Object value = excludedField.get(cfg);
        assertEquals("The excludedCipherSuites field should contain the supplied string",
                cipherList, value);

        // Act – set null (clearing the configuration)
        cfg.setExcludedCipherSuites(null);

        // Assert – the field should now be null
        Object clearedValue = excludedField.get(cfg);
        assertNull("The excludedCipherSuites field should be null after setting null", clearedValue);
    }
}
