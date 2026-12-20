package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import java.security.SecureRandom;

/**
 * Tests {@link SSLContextFactoryBean#createContext(ContextAware)}.
 */
public class SSLContextFactoryBean_createContext_1_SBTest {

    @Test
    public void testCreateContext() throws Exception {
        // Create a bean that returns deterministic values for the protected helpers.
        SSLContextFactoryBean bean = new SSLContextFactoryBean() {
            // NOTE: @Override annotations have been removed to stay compatible with
            // the exact method signatures present in the version of Logback used
            // for the test compilation.

            public String getProtocol() {
                return "TLS";
            }

            public String getProvider() {
                // No provider – use the default implementation.
                return null;
            }

            protected KeyManager[] createKeyManagers(ContextAware context) {
                // Return an empty array – sufficient for the test.
                return new KeyManager[0];
            }

            protected TrustManager[] createTrustManagers(ContextAware context) {
                // Return an empty array – sufficient for the test.
                return new TrustManager[0];
            }

            protected SecureRandom createSecureRandom(ContextAware context) {
                // No SecureRandom needed for this test.
                return null;
            }
        };

        // Mock the ContextAware to verify that the bean logs the expected info message.
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Invoke the method under test.
        SSLContext sslContext = bean.createContext(mockContext);

        // Basic assertions about the returned SSLContext.
        assertNotNull("SSLContext should not be null", sslContext);
        assertEquals("Protocol should be TLS", "TLS", sslContext.getProtocol());

        // Verify that the bean added an informational message containing the protocol and provider.
        Mockito.verify(mockContext).addInfo(Mockito.matches("SSL protocol 'TLS' provider 'null'"));
    }
}
