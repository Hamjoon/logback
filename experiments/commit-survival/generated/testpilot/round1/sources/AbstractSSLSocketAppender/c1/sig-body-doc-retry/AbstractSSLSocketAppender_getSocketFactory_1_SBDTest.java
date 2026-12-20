package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.SSLSocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSocketFactory()}.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_SBDTest {

    @Test
    public void testGetSocketFactory() throws Exception {
        // Create a mock ConfigurableSSLSocketFactory
        ConfigurableSSLSocketFactory mockFactory = Mockito.mock(ConfigurableSSLSocketFactory.class);

        // Use a concrete implementation of AbstractSSLSocketAppender.
        // SSLSocketAppender is a concrete subclass provided by Logback.
        SSLSocketAppender appender = new SSLSocketAppender();

        // Before any configuration the socket factory should be null.
        assertNull("SocketFactory should be null before it is set", appender.getSocketFactory());

        // The socketFactory field is private, so set it via reflection.
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        socketFactoryField.set(appender, mockFactory);

        // The getter should now return the same instance that was set.
        assertSame(
                "getSocketFactory should return the configured socketFactory",
                mockFactory,
                appender.getSocketFactory()
        );
    }
}
