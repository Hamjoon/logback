package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.InetAddress;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_SBDTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector with a valid constructor and a mock exception handler
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 0;                     // any port is fine for this unit test
        long reconnectionDelay = 0L;     // no reconnection delay needed
        long maxDelay = 0L;              // no max delay needed
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, reconnectionDelay, maxDelay);

        // The ExceptionHandler type is a nested interface inside DefaultSocketConnector
        DefaultSocketConnector.ExceptionHandler mockHandler = Mockito.mock(DefaultSocketConnector.ExceptionHandler.class);

        // Act: set the exception handler
        connector.setExceptionHandler(mockHandler);

        // Assert: the private field "exceptionHandler" now holds the same instance
        Field field = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        field.setAccessible(true);
        Object actualHandler = field.get(connector);
        assertSame("The exception handler should be set to the provided instance", mockHandler, actualHandler);
    }
}
