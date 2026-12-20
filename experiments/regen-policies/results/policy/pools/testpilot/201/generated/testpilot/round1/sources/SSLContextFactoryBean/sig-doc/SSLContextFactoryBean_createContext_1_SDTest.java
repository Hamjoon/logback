package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;

/**
 * Tests for {@link SSLContextFactoryBean#createContext(ContextAware)}.
 */
public class SSLContextFactoryBean_createContext_1_SDTest {

    @Test
    public void testCreateContext() throws Exception {
        // Arrange: create the bean and configure a known protocol
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setProtocol("TLS");               // use a standard protocol
        // No keystore/truststore configuration – rely on defaults

        // Mock a ContextAware to satisfy the method contract
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Act: create the SSLContext
        SSLContext sslContext = bean.createContext(mockContext);

        // Assert: the context is non‑null and uses the requested protocol
        assertNotNull("SSLContext should not be null", sslContext);
        assertEquals("SSLContext protocol should match the bean configuration",
                     "TLS", sslContext.getProtocol());
    }
}
