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
public class SSLContextFactoryBean_createContext_1_STest {

    @Test
    public void testCreateContext() throws Exception {
        // Arrange: a fresh bean with default configuration and a mocked ContextAware
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        ContextAware contextAware = Mockito.mock(ContextAware.class);

        // Act: create the SSLContext
        SSLContext sslContext = bean.createContext(contextAware);

        // Assert: a non‑null SSLContext is returned and its protocol starts with "TLS" or "SSL"
        assertNotNull("SSLContext should not be null", sslContext);
        assertThat("SSLContext protocol should start with TLS or SSL",
                sslContext.getProtocol(),
                Matchers.anyOf(Matchers.startsWith("TLS"), Matchers.startsWith("SSL")));

        // Verify that the bean did not report any errors to the ContextAware
        Mockito.verify(contextAware, Mockito.never())
                .addError(Mockito.anyString(), Mockito.any(Throwable.class));
        Mockito.verify(contextAware, Mockito.never())
                .addError(Mockito.anyString());
    }
}
