package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;

/**
 * Tests for {@link SSLContextFactoryBean#createContext(ContextAware)}.
 */
public class SSLContextFactoryBean_createContext_1_STest {

    @Test
    public void testCreateContext() throws Exception {
        // Arrange: a mock ContextAware (used only for logging inside the bean)
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // The bean under test – configure it with the minimal, valid settings.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        // Explicitly request the default TLS protocol; this is guaranteed to exist on any JDK.
        bean.setProtocol("TLS");

        // Act: create the SSLContext.
        SSLContext sslContext = bean.createContext(mockContext);

        // Assert: the context is created and uses the requested protocol.
        assertNotNull("SSLContext should not be null", sslContext);
        assertThat("SSLContext protocol should be TLS (case‑insensitive)",
                sslContext.getProtocol(), Matchers.equalToIgnoringCase("TLS"));
    }
}
