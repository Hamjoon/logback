package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;

/**
 * Tests {@link SSLContextFactoryBean#createContext(ContextAware)}.
 */
public class SSLContextFactoryBean_createContext_1_SDTest {

    @Test
    public void testCreateContext() throws Exception {
        // Arrange: create the bean with the default TLS protocol
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setProtocol("TLS");               // explicit, but the default is also TLS
        // No keystore/truststore configuration – we rely on the JDK defaults

        // Mock a ContextAware – the bean only uses it for status messages
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Act: create the SSLContext
        SSLContext sslContext = bean.createContext(mockContext);

        // Assert: a non‑null SSLContext is returned and its protocol matches the request
        assertNotNull("SSLContext should not be null", sslContext);
        assertThat("SSLContext protocol should be TLS (case‑insensitive)",
                sslContext.getProtocol(), Matchers.equalToIgnoringCase("TLS"));
    }
}
