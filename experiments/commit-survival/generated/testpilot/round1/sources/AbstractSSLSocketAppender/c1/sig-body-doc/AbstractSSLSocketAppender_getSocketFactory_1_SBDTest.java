package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSocketFactory()}.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_SBDTest {

    @Test
    public void testGetSocketFactory() {
        // Create a mock ConfigurableSSLSocketFactory
        ConfigurableSSLSocketFactory mockFactory = Mockito.mock(ConfigurableSSLSocketFactory.class);

        // Instantiate a concrete subclass of the abstract appender.
        // The generic type parameter can be any Object; we use Object here.
        AbstractSSLSocketAppender<Object> appender = new AbstractSSLSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing.
            }
        };

        // Before any configuration the socket factory should be null.
        assertNull("SocketFactory should be null before it is set", appender.getSocketFactory());

        // Directly assign the mock factory to the protected field.
        appender.socketFactory = mockFactory;

        // The getter should now return the same instance that was set.
        assertSame("getSocketFactory should return the configured socketFactory",
                mockFactory, appender.getSocketFactory());
    }
}
