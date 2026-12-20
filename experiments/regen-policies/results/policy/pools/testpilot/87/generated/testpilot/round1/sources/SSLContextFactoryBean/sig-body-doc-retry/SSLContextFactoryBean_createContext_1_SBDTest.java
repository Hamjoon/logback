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
        SSLContextFactoryBean realBean = new SSLContextFactoryBean();
        // configure the bean via its public setters (no @Override needed)
        realBean.setProtocol("TLS");
        realBean.setProvider(null); // use the platform default provider

        // create a spy so we can stub the protected helper methods
        SSLContextFactoryBean bean = Mockito.spy(realBean);

        // stub the protected methods that would otherwise try to load real key/trust stores
        Mockito.doReturn(new KeyManager[0])
                .when(bean).createKeyManagers(Mockito.any(ContextAware.class));
        Mockito.doReturn(new TrustManager[0])
                .when(bean).createTrustManagers(Mockito.any(ContextAware.class));
        Mockito.doReturn(null)
                .when(bean).createSecureRandom(Mockito.any(ContextAware.class));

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
                // The message must contain the protocol and a provider name (or the word "default").
                return argument != null
                        && argument.contains("SSL protocol 'TLS'")
                        && argument.toLowerCase().contains("provider");
            }

            @Override
            public String toString() {
                return "argument containing \"SSL protocol 'TLS'\" and \"provider\"";
            }
        }));
    }
}
