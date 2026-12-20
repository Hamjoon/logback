package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.SocketFactory;

public class AbstractSSLSocketAppender_getSocketFactory_1_SBTest {

    @Test
    public void testGetSocketFactory() {
        // Arrange: create a mock SocketFactory and an appender instance
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);
        AbstractSSLSocketAppender<Object> appender = new AbstractSSLSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Act: set the protected field (accessible because we are in the same package)
        appender.socketFactory = mockFactory;
        SocketFactory result = appender.getSocketFactory();

        // Assert: the getter should return the exact instance we set
        assertSame("Returned SocketFactory should be the one set", mockFactory, result);
    }
}
