package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.SSLParameters;

public class SSLParametersConfiguration_setNeedClientAuth_13_SDTest {

    @Test
    public void testSetNeedClientAuth() {
        // Arrange: create a fresh configuration and SSLParameters instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        SSLParameters sslParameters = new SSLParameters();

        // Pre‑condition: the default need‑client‑auth flag on SSLParameters is false
        assertFalse("Pre‑condition failed: needClientAuth should be false by default",
                sslParameters.getNeedClientAuth());

        // Act: set the needClientAuth flag via the configuration object and apply it
        config.setNeedClientAuth(Boolean.TRUE);
        config.configure(sslParameters);

        // Assert: the SSLParameters instance now reflects the configured flag
        assertTrue("SSLParameters should have needClientAuth set to true after configuration",
                sslParameters.getNeedClientAuth());
    }
}
