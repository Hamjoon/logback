package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_setProvider_15_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the bean and configure it
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setAlgorithm("TLS");                 // use a standard algorithm
        bean.setProvider("SunJSSE");              // the provider we want to test

        // SSLContextFactoryBean extends ContextAwareBase, which expects a ContextAware
        // implementation for logging. Provide a mock to avoid NPEs during bean operation.
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        bean.setContextAware(mockContextAware);

        // Act: obtain the SSLContext instance
        SSLContext sslContext = bean.getObject();

        // Assert: the SSLContext should have been created with the specified provider
        assertNotNull("SSLContext should not be null", sslContext);
        assertNotNull("Provider of the SSLContext should not be null", sslContext.getProvider());
        assertEquals("Provider name should match the one set via setProvider",
                "SunJSSE", sslContext.getProvider().getName());
    }
}
