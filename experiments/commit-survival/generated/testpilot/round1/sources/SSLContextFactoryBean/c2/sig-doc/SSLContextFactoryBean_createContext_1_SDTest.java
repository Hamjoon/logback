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
        // Arrange: create the bean and configure a minimal, valid setup.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setProtocol("TLS");               // explicit protocol to make the expectation clear
        // No keystore/truststore is set – the bean should fall back to the default JDK trust material.

        // Mock a ContextAware to capture any status messages the bean might emit.
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Act: create the SSLContext.
        SSLContext sslContext = bean.createContext(mockContext);

        // Assert: the returned SSLContext must be non‑null and use a TLS protocol.
        assertNotNull("SSLContext should not be null", sslContext);
        assertThat("SSLContext protocol should start with TLS",
                sslContext.getProtocol(), Matchers.startsWith("TLS"));

        // Verify that the bean did not report any errors via the ContextAware.
        Mockito.verify(mockContext, Mockito.never())
                .addError(Mockito.anyString(), Mockito.any(Throwable.class));
    }
}
