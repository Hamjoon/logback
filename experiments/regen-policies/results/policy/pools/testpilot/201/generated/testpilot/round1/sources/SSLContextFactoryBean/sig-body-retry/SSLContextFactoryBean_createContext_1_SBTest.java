package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLContext;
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
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        // configure the bean – we want TLS and the default provider (null)
        bean.setProtocol("TLS");
        bean.setProvider(null);
        // No key/trust material – the defaults will return null arrays
        bean.setKeyStore(null);
        bean.setKeyStorePassword(null);
        bean.setTrustStore(null);
        bean.setSecureRandom(null);

        // Act: invoke the method under test
        SSLContext sslContext = bean.createContext(context);

        // Assert: the returned SSLContext is not null and uses the expected protocol
        assertNotNull("SSLContext should not be null", sslContext);
        assertEquals("SSL protocol should be TLS", "TLS", sslContext.getProtocol());

        // Verify that ContextAware.addInfo was called with a message containing protocol and provider
        verify(context, times(1)).addInfo(infoCaptor.capture());
        String loggedInfo = infoCaptor.getValue();
        assertNotNull("Info message should not be null", loggedInfo);
        assertThat("Info message should contain the protocol",
                loggedInfo, org.hamcrest.Matchers.containsString("TLS"));
        // Provider is null, so the message should contain the word 'null' for the provider part
        assertThat("Info message should contain the provider (null)",
                loggedInfo, org.hamcrest.Matchers.containsString("provider 'null'"));
    }
}
