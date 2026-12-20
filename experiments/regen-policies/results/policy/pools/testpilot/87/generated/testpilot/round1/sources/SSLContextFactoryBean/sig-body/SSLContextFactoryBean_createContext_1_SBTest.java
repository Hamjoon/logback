package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.argThat;

import javax.net.ssl.SSLContext;
import javax.net.ssl.KeyManager;
import javax.net.ssl.TrustManager;
import java.security.SecureRandom;

/**
 * Tests {@link SSLContextFactoryBean#createContext(ContextAware)}.
 * The bean is subclassed to supply deterministic values for the
 * protected factory methods so that the test does not depend on
 * external keystores or providers.
 */
public class SSLContextFactoryBean_createContext_1_SBTest {

    @Test
    public void testCreateContext() throws Exception {
        // Mock ContextAware to capture the informational message.
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Subclass SSLContextFactoryBean to control the behaviour of the
        // protected helper methods.
        SSLContextFactoryBean bean = new SSLContextFactoryBean() {
            @Override
            public String getProtocol() {
                return "TLS";
            }

            @Override
            public String getProvider() {
                // Use the default provider.
                return null;
            }

            @Override
            protected KeyManager[] createKeyManagers(ContextAware context) {
                // No key managers for this test.
                return null;
            }

            @Override
            protected TrustManager[] createTrustManagers(ContextAware context) {
                // No trust managers for this test.
                return null;
            }

            @Override
            protected SecureRandom createSecureRandom(ContextAware context) {
                // No SecureRandom for this test.
                return null;
            }
        };

        // Invoke the method under test.
        SSLContext sslContext = bean.createContext(mockContext);

        // Basic assertions about the returned SSLContext.
        assertNotNull("SSLContext should not be null", sslContext);
        assertEquals("Protocol should be TLS", "TLS", sslContext.getProtocol());

        // Verify that the ContextAware received an informational message
        // containing the protocol name.
        Mockito.verify(mockContext).addInfo(argThat(
                (String msg) -> msg != null && msg.contains("SSL protocol 'TLS'")
        ));
    }
}
