package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import java.security.SecureRandom;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Tests {@link SSLContextFactoryBean#createContext(ContextAware)}.
 */
public class SSLContextFactoryBean_createContext_1_SBDTest {

    /**
     * Verifies that {@code createContext} returns an {@link SSLContext} with the
     * expected protocol and that a status message containing the protocol and
     * provider is sent to the supplied {@link ContextAware}.
     */
    @Test
    public void testCreateContext() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a bean that returns deterministic values for the protected
        // methods used by createContext.
        // --------------------------------------------------------------------
        class TestBean extends SSLContextFactoryBean {
            @Override
            public String getProtocol() {
                return "TLS";
            }

            @Override
            public String getProvider() {
                // No explicit provider – use the platform default.
                return null;
            }

            @Override
            protected KeyManager[] createKeyManagers(ContextAware context) {
                // No key material needed for this test.
                return new KeyManager[0];
            }

            @Override
            protected TrustManager[] createTrustManagers(ContextAware context) {
                // No trust material needed for this test.
                return new TrustManager[0];
            }

            @Override
            protected SecureRandom createSecureRandom(ContextAware context) {
                // Let the SSLContext use its default SecureRandom.
                return null;
            }
        }

        SSLContextFactoryBean bean = new TestBean();

        // Mock ContextAware to capture the info message.
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // --------------------------------------------------------------------
        // Act – invoke the method under test.
        // --------------------------------------------------------------------
        SSLContext sslContext = bean.createContext(mockContext);

        // --------------------------------------------------------------------
        // Assert – the SSLContext is correctly initialised.
        // --------------------------------------------------------------------
        assertNotNull("SSLContext should not be null", sslContext);
        assertEquals("Protocol should be TLS", "TLS", sslContext.getProtocol());

        // Verify that an info message containing the protocol and provider was added.
        Mockito.verify(mockContext).addInfo(argThat(new ArgumentMatcher<String>() {
            @Override
            public boolean matches(String argument) {
                // The message must contain the protocol and a provider name.
                return argument != null
                        && argument.contains("SSL protocol 'TLS'")
                        && argument.contains("provider");
            }

            @Override
            public String toString() {
                return "argument containing \"SSL protocol 'TLS'\" and \"provider\"";
            }
        }));
    }
}
