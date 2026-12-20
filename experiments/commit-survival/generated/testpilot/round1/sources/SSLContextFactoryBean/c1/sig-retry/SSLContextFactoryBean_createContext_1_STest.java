package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;

/**
 * Tests {@link SSLContextFactoryBean#createContext(ContextAware)}.
 * The test verifies that a non‑null {@link SSLContext} is created with the
 * default protocol (TLS) when the bean is used with a mock {@link ContextAware}
 * and no additional configuration is supplied.
 */
public class SSLContextFactoryBean_createContext_1_STest {

    @Test
    public void testCreateContext() throws Exception {
        // Arrange: create the bean and a mock ContextAware.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        // The bean defaults to the "TLS" protocol; we do not set any keystore/truststore
        // to keep the test simple and focused on the successful creation path.
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Act: invoke the method under test.
        SSLContext sslContext = bean.createContext(mockContext);

        // Assert: a non‑null SSLContext is returned and its protocol is TLS.
        assertNotNull("SSLContext should not be null", sslContext);
        assertEquals("SSLContext protocol should be TLS", "TLS", sslContext.getProtocol());

        // Verify that the bean did not report any errors to the ContextAware.
        // In newer versions of Mockito the method is verifyNoInteractions.
        Mockito.verifyNoInteractions(mockContext);
    }
}
