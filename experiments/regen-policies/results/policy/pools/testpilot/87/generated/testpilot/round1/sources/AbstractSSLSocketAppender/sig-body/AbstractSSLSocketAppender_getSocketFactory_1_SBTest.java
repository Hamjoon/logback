package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.SocketFactory;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the protected {@code getSocketFactory()} method of {@link AbstractSSLSocketAppender}.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_SBTest {

    @Test
    public void testGetSocketFactory() throws Exception {
        // Create a minimal concrete subclass of the abstract appender.
        AbstractSSLSocketAppender<Object> appender = new AbstractSSLSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // Mock a SocketFactory instance.
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Use reflection to inject the mock into the protected 'socketFactory' field.
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        socketFactoryField.set(appender, mockFactory);

        // Verify that the getter returns the same instance that was injected.
        SocketFactory returnedFactory = appender.getSocketFactory();
        assertSame("The returned SocketFactory should be the one that was set via reflection",
                mockFactory, returnedFactory);
    }
}
