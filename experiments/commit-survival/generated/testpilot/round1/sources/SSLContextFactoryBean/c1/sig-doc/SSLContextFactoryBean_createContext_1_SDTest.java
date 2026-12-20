package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;

/**
 * Tests the {@link SSLContextFactoryBean#createContext(ContextAware)} method.
 */
public class SSLContextFactoryBean_createContext_1_SDTest {

    @Test
    public void testCreateContext() throws Exception {
        // Arrange: create the bean and a mock ContextAware
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        // The default protocol used by Logback's SSLContextFactoryBean is "TLS".
        // Setting it explicitly makes the test deterministic.
        bean.setProtocol("TLS");
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Act: create the SSLContext
        SSLContext sslContext = bean.createContext(mockContext);

        // Assert: the returned SSLContext should be non‑null and of the expected type.
        assertNotNull("SSLContext should not be null", sslContext);
        assertTrue("Returned object should be an instance of SSLContext",
                sslContext instanceof SSLContext);
        // The protocol of the created context should match what we configured.
        assertEquals("TLS", sslContext.getProtocol());
    }
}
