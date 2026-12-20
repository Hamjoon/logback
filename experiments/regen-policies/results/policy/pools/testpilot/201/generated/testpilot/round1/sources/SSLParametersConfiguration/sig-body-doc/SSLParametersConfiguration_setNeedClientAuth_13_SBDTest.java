package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.SSLParameters;

/**
 * Tests for {@link SSLParametersConfiguration#setNeedClientAuth(Boolean)}.
 */
public class SSLParametersConfiguration_setNeedClientAuth_13_SBDTest {

    @Test
    public void testSetNeedClientAuth() {
        // Arrange: create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act: set the need‑client‑auth flag to true
        config.setNeedClientAuth(Boolean.TRUE);

        // Apply the configuration to a real SSLParameters instance
        SSLParameters sslParameters = new SSLParameters();
        config.applyTo(sslParameters);

        // Assert: the SSLParameters instance reflects the flag that was set
        assertTrue("SSLParameters should have needClientAuth set to true",
                sslParameters.getNeedClientAuth());

        // Also verify that the internal field of the configuration holds the same value
        // (the getter is package‑private, so we use reflection as a safety net)
        try {
            java.lang.reflect.Field field = SSLParametersConfiguration.class
                    .getDeclaredField("needClientAuth");
            field.setAccessible(true);
            Object value = field.get(config);
            assertEquals("Configuration's needClientAuth field should be Boolean.TRUE",
                    Boolean.TRUE, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }
}
