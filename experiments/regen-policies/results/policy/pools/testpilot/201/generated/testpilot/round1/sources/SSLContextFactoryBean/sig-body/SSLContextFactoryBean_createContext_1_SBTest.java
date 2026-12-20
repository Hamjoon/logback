package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import java.security.SecureRandom;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SSLContextFactoryBean_createContext_1_SBTest {

    @Test
    public void testCreateContext() throws Exception {
        // Arrange: mock ContextAware to capture the info message
        ContextAware context = mock(ContextAware.class);
        ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);

        // Create a concrete SSLContextFactoryBean with deterministic behaviour
        SSLContextFactoryBean bean = new SSLContextFactoryBean() {
            @Override
            public String getProtocol() {
                return "TLS";
            }

            @Override
            public String getProvider() {
                // No explicit provider – use the default one
                return null;
            }

            @Override
            protected KeyManager[] createKeyManagers(ContextAware ctx) {
                // No key material for this test
                return null;
            }

            @Override
            protected TrustManager[] createTrustManagers(ContextAware ctx) {
                // No trust material for this test
                return null;
            }

            @Override
            protected SecureRandom createSecureRandom(ContextAware ctx) {
                // Let the SSLContext use its default SecureRandom
                return null;
            }
        };

        // Act: invoke the method under test
        SSLContext sslContext = bean.createContext(context);

        // Assert: the returned SSLContext is not null and uses the expected protocol
        assertNotNull("SSLContext should not be null", sslContext);
        assertEquals("SSL protocol should be TLS", "TLS", sslContext.getProtocol());

        // Verify that ContextAware.addInfo was called with a message containing protocol and provider
        verify(context, times(1)).addInfo(infoCaptor.capture());
        String loggedInfo = infoCaptor.getValue();
        assertNotNull("Info message should not be null", loggedInfo);
        assertThat("Info message should contain the protocol", loggedInfo, org.hamcrest.Matchers.containsString("TLS"));
        // Provider is null, so the message should contain the word 'null' for the provider part
        assertThat("Info message should contain the provider (null)", loggedInfo, org.hamcrest.Matchers.containsString("provider 'null'"));
    }
}
