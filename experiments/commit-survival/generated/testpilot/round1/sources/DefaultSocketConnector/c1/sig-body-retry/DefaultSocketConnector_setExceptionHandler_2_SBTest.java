package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.InetAddress;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(SocketConnectorExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_SBTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector with minimal viable arguments
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 0;
        // Use a simple DelayStrategy implementation (no delay)
        DelayStrategy delayStrategy = new DelayStrategy() {
            @Override
            public long getDelay() {
                return 0L;
            }
        };
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delayStrategy);

        // Create a mock exception handler of the correct type
        SocketConnectorExceptionHandler mockHandler = Mockito.mock(SocketConnectorExceptionHandler.class);

        // Act: set the exception handler
        connector.setExceptionHandler(mockHandler);

        // Assert: the private field "exceptionHandler" now holds the same instance
        Field field = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        field.setAccessible(true);
        Object actualHandler = field.get(connector);
        assertSame("The exception handler should be stored unchanged", mockHandler, actualHandler);
    }
}
