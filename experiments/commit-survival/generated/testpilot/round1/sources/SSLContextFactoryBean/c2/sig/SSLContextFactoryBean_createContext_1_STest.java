package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;

/**
 * Tests for {@link SSLContextFactoryBean#createContext(ContextAware)}.
 */
public class SSLContextFactoryBean_createContext_1_STest {

    @Test
    public void testCreateContext() throws Exception {
        // Arrange: create the bean and configure it with a known protocol.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        // Explicitly set a protocol that is guaranteed to be available on the JDK.
        bean.setProtocol("TLS");

        // Mock a ContextAware – the bean only uses it for logging, so a simple mock is sufficient.
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Act: invoke the method under test.
        SSLContext sslContext = bean.createContext(mockContext);

        // Assert: a non‑null SSLContext is returned and it uses the requested protocol.
        assertNotNull("SSLContext should not be null", sslContext);
        assertEquals("SSLContext protocol should match the bean's protocol",
                     "TLS", sslContext.getProtocol());
    }
}
