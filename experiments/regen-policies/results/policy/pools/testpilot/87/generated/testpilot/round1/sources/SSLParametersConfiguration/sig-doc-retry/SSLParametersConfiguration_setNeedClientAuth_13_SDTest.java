package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.SSLParameters;

/**
 * Test that {@link SSLParametersConfiguration#setNeedClientAuth(Boolean)} correctly
 * configures an {@link SSLConfigurable} implementation.
 */
public class SSLParametersConfiguration_setNeedClientAuth_13_SDTest {

    /**
     * Simple {@link SSLConfigurable} implementation that stores the
     * {@link SSLParameters} it receives via {@code setSSLParameters}.
     */
    private static class DummySSLConfigurable implements SSLConfigurable {
        private SSLParameters sslParameters;

        @Override
        public void setSSLParameters(SSLParameters sslParameters) {
            this.sslParameters = sslParameters;
        }

        SSLParameters getSSLParameters() {
            return sslParameters;
        }
    }

    @Test
    public void testSetNeedClientAuth() {
        // Arrange: create a fresh configuration and a dummy SSLConfigurable
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        DummySSLConfigurable dummy = new DummySSLConfigurable();

        // Pre‑condition: the dummy has not received any SSLParameters yet
        assertNull("Pre‑condition failed: dummy should not have SSLParameters yet",
                dummy.getSSLParameters());

        // Act: set the needClientAuth flag via the configuration object and apply it
        config.setNeedClientAuth(Boolean.TRUE);
        config.configure(dummy);

        // Retrieve the SSLParameters that were passed to the dummy
        SSLParameters sslParameters = dummy.getSSLParameters();

        // Assert: the SSLParameters instance is not null and reflects the configured flag
        assertNotNull("SSLParameters should have been set on the dummy", sslParameters);
        assertTrue("SSLParameters should have needClientAuth set to true after configuration",
                sslParameters.getNeedClientAuth());
    }
}
